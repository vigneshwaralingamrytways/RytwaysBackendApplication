package com.rytways.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.InvoiceHeaderEntity;
import com.rytways.model.ManageProject;
import com.rytways.model.PaymentDetailsEntity;
import com.rytways.model.ProjectBillEntity;
import com.rytways.repository.InvoiceHeaderRepo;
import com.rytways.repository.ManageProjectRepo;
import com.rytways.repository.PaymentDetailsRepo;
import com.rytways.repository.ProjectBillRepo;

@Service

public class ProjectBillService {

	@Autowired
	ProjectBillRepo projectBillRepo;
	@Autowired
	InvoiceHeaderRepo invoiceHeaderRepo;
	@Autowired
	ManageProjectRepo manageProjectRepo;
	@Autowired
	PaymentDetailsRepo paymentDetailsRepo;

	public List<ProjectBillEntity> getAllProjectBill() {
		return projectBillRepo.findAll();

	}

	public List<Map<String, Object>> getByProjectBillId(Long projectId) {

		ManageProject project = manageProjectRepo.findById(projectId)
				.orElseThrow(() -> new RuntimeException(" cant find the project with this id:" + projectId));

		List<ProjectBillEntity> AllProjectBill = projectBillRepo.findByProjectId(projectId);

//		List billForProject = new ArrayList<>();
		List<Map<String, Object>> billForProject = new ArrayList<>();
		for (ProjectBillEntity bill : AllProjectBill) {
			Map<String, Object> map = new HashMap<>();
			map.put("invoiceHeader", bill.getInvoiceHeaderEntity());
			map.put("bill", bill);
			map.put("PaymentDetails",
					paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(bill.getInvoiceHeaderId()));
			billForProject.add(map);
		}

		return billForProject;
	}

	public ProjectBillEntity createBill(ProjectBillEntity projectBill) {
		Optional<PaymentDetailsEntity> paymentOpt = paymentDetailsRepo
				.findByInvoiceHeader_InvoiceHeaderId(projectBill.getInvoiceHeaderId());
//				.orElseThrow(() -> new RuntimeException(
//						"Payment details not found for Invoice ID: " + projectBill.getInvoiceHeaderId()));

		
		
		PaymentDetailsEntity	payment=paymentOpt.get();
		
		BigDecimal grossAmount = payment.getGrossAmount() != null ? payment.getGrossAmount() : BigDecimal.ZERO;
		BigDecimal oldUtlizedMount = payment.getUtilizedAmount() != null ? payment.getUtilizedAmount()
				: BigDecimal.ZERO;
		BigDecimal newUtilizedInput = projectBill.getUtilizedAmount() != null ? projectBill.getUtilizedAmount()
				: BigDecimal.ZERO;

		BigDecimal updatedTotalUtilized = oldUtlizedMount.add(newUtilizedInput);

		if (updatedTotalUtilized.compareTo(grossAmount) > 0) {
			throw new RuntimeException("utilizedamouint cant be more than invoiceamount");
		}

		payment.setUtilizedAmount(updatedTotalUtilized);
		paymentDetailsRepo.save(payment);
		return projectBillRepo.save(projectBill);
	}

	public String deleteBill(ProjectBillEntity projectBillEntity) {
		BigDecimal BillUtilizedAmount = projectBillEntity.getUtilizedAmount();
		ManageProject project = projectBillEntity.getProject();
		InvoiceHeaderEntity invoice = projectBillEntity.getInvoiceHeaderEntity();
		PaymentDetailsEntity payment = invoice.getPaymentDetails();
		BigDecimal oldInvoicedAmount = BigDecimal
				.valueOf(project.getInvoicedAmount() != null ? project.getInvoicedAmount() : 0);
		project.setInvoicedAmount(oldInvoicedAmount.subtract(BillUtilizedAmount).doubleValue());

		BigDecimal oldPaymentBalance = payment.getBalanceAmount() != null ? payment.getBalanceAmount()
				: BigDecimal.ZERO;

		payment.setBalanceAmount(oldPaymentBalance.add(BillUtilizedAmount));
		BigDecimal oldProjectBalance = BigDecimal.valueOf(project.getBalanceAmount()) != null
				? BigDecimal.valueOf(project.getBalanceAmount())
				: BigDecimal.ZERO;
		project.setBalanceAmount(oldProjectBalance.add(BillUtilizedAmount).doubleValue());

		payment.getUtilizedAmount();
		payment.setUtilizedAmount(payment.getUtilizedAmount().subtract(BillUtilizedAmount));
		payment.setInvoiceHeader(invoice);

		manageProjectRepo.save(project);
		paymentDetailsRepo.save(payment);
		Long billId = projectBillEntity.getBillId();

		projectBillRepo.deleteById(billId);
		return "Bill is Deleted billId:" + billId;
	}

	public ProjectBillEntity updateBill(ProjectBillEntity request) {
		ProjectBillEntity existingBill = projectBillRepo.findById(request.getBillId())
				.orElseThrow(() -> new RuntimeException("Bill not found with ID: " + request.getBillId()));
		ManageProject project = manageProjectRepo.findById(request.getProjectId())
				.orElseThrow(() -> new RuntimeException("Project not found"));
		Optional<PaymentDetailsEntity> paymentOpt = paymentDetailsRepo
				.findByInvoiceHeader_InvoiceHeaderId(request.getInvoiceHeaderId());
		
		PaymentDetailsEntity payment=paymentOpt.get();
		
		if (payment == null) {
			throw new RuntimeException("Payment details not found for this Invoice");
		}

		BigDecimal oldAmount = existingBill.getUtilizedAmount();

		BigDecimal newAmount = request.getUtilizedAmount();
		// rev the proj total
		BigDecimal currentInvoiced = project.getInvoicedAmount() != null
				? BigDecimal.valueOf(project.getInvoicedAmount())
				: BigDecimal.ZERO;
		BigDecimal revertedInvoiced = currentInvoiced.subtract(oldAmount);
		// rev inve tot
		BigDecimal revertedInvoiceUtilized = payment.getUtilizedAmount().subtract(oldAmount);
		BigDecimal revertedInvoiceBalance = payment.getBalanceAmount().add(oldAmount);

		if (revertedInvoiceBalance.compareTo(newAmount) < 0) {
			throw new RuntimeException("New amount exceeds available Invoice Balance: " + revertedInvoiceBalance);
		}
		BigDecimal finalInvoicedTotal = revertedInvoiced.add(newAmount);
		if (finalInvoicedTotal.compareTo(BigDecimal.valueOf(project.getProjectValue())) > 0) {
			throw new RuntimeException("Total Invoiced amount exceeds Project Value");
		}
		project.setInvoicedAmount(finalInvoicedTotal.doubleValue());
		project.setBalanceAmount(
				BigDecimal.valueOf(project.getProjectValue()).subtract(finalInvoicedTotal).doubleValue());
		manageProjectRepo.save(project);
		payment.setUtilizedAmount(revertedInvoiceUtilized.add(newAmount));
		payment.setBalanceAmount(revertedInvoiceBalance.subtract(newAmount));
		paymentDetailsRepo.save(payment);
		existingBill.setUtilizedAmount(newAmount);
		return projectBillRepo.save(existingBill);

	}

}
