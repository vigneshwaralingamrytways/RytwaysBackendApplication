package com.rytways.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.InvoiceDetailsEntity;
import com.rytways.model.InvoiceHeaderEntity;
import com.rytways.model.PaymentDetailsEntity;
import com.rytways.repository.InvoiceDetailsRepo;
import com.rytways.repository.InvoiceHeaderRepo;
import com.rytways.repository.MakePaymentRepo;
import com.rytways.repository.PaymentDetailsRepo;

@Service
public class PaymentDetailsService {

	@Autowired
	PaymentDetailsRepo paymentDetailsRepo;
	@Autowired
	InvoiceHeaderRepo invoiceHeaderRepo;

	@Autowired
	InvoiceDetailsRepo invoiceDetailsRepo;
	@Autowired
	MakePaymentRepo makePaymentRepo;

//	public List<Long> getAllRefrenceIDs() {
//		List<PaymentDetailsEntity> allPayment=paymentDetailsRepo.findAll();
//		
//		List<Long> invouceHeadeerIds=null;
//		for(PaymentDetailsEntity payment:allPayment) {
//			invouceHeadeerIds.add(payment.getInvoiceHeaderId());
//		}
//		return invouceHeadeerIds;
//	}

	public PaymentDetailsEntity createPaymentDetails(PaymentDetailsEntity paymentDetails, Long headerID) {
//		long id = paymentDetails.getInvoiceHeader().getInvoiceHeaderId();
		System.out.println("id is:" + headerID);
		InvoiceHeaderEntity header = invoiceHeaderRepo.findById(headerID)
				.orElseThrow(() -> new RuntimeException("Header not found"));
//		Long headerId = paymentDetails.getInvoiceHeader().getInvoiceHeaderId();
// margin price 
		List<InvoiceDetailsEntity> invDetails = invoiceDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(headerID);

		BigDecimal totalBuyingPrice = invoiceDetailsRepo.getTotalBuyingPriceByHeaderId(headerID);
		BigDecimal totalMarginPrice = invoiceDetailsRepo.getTotalMarginAmountByHeaderId(headerID);
//		 
		Optional<PaymentDetailsEntity> existPaymentDetailsOpt = paymentDetailsRepo
				.findByInvoiceHeader_InvoiceHeaderId(headerID);
		PaymentDetailsEntity existPaymentDetails = existPaymentDetailsOpt.get();

		PaymentDetailsEntity paymentDetail = (existPaymentDetails != null) ? existPaymentDetails
				: new PaymentDetailsEntity();
		paymentDetail.setInvoiceHeader(header);
		paymentDetail.setTotalMarginAmount(totalMarginPrice);
		paymentDetail.setTotalBuyingPrice(totalBuyingPrice);

		paymentDetail.setGrossAmount(paymentDetails.getGrossAmount());
		paymentDetail.setCgst(paymentDetails.getCgst());
		paymentDetail.setSgst(paymentDetails.getSgst());
		paymentDetail.setIgst(paymentDetails.getIgst());
		paymentDetail.setTotalGst(paymentDetails.getTotalGst());
		paymentDetail.setNetTotal(paymentDetails.getNetTotal());
		paymentDetail.setBalanceAmount(paymentDetails.getBalanceAmount());
		paymentDetail.setAdvance(paymentDetails.getAdvance());
		paymentDetail.setTypeofPaymentDetails(header.getTypeOfInvoiceHeader());

		return paymentDetailsRepo.save(paymentDetail);
	}

	public List<PaymentDetailsEntity> getAllPaymentDetails() {
		return paymentDetailsRepo.findAll();
	}

	public PaymentDetailsEntity getPaymentDetailsById(Long id) {
		return paymentDetailsRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("Payment Details not found with id: " + id));
	}

	public PaymentDetailsEntity updatePaymentDetails(Long id, PaymentDetailsEntity request) {

		PaymentDetailsEntity existing = paymentDetailsRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("Payment Details not found with id: " + id));

		Long headerID = request.getInvoiceHeaderId();
		BigDecimal totalBuyingPrice = invoiceDetailsRepo.getTotalBuyingPriceByHeaderId(headerID);
		BigDecimal totalMarginPrice = invoiceDetailsRepo.getTotalMarginAmountByHeaderId(headerID);

		existing.setTotalMarginAmount(totalMarginPrice);
		existing.setTotalBuyingPrice(totalBuyingPrice);

		existing.setGrossAmount(request.getGrossAmount());
		existing.setCgst(request.getCgst());
		existing.setSgst(request.getSgst());
		existing.setIgst(request.getIgst());
		existing.setTotalGst(request.getTotalGst());
		existing.setNetTotal(request.getNetTotal());
		existing.setBalanceAmount(request.getBalanceAmount());

		return paymentDetailsRepo.save(existing);
	}

	public String deletePaymentDetails(Long id) {
		if (!paymentDetailsRepo.existsById(id)) {
			throw new RuntimeException("Payment Details not found with id: " + id);
		}
		paymentDetailsRepo.deleteById(id);
		return "Payment Details deleted successfully. Id: " + id;
	}

	public Optional<PaymentDetailsEntity> getPaymentByInvoiceHeaderId(Long invoiceHeaderId) {

		return paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(invoiceHeaderId);
//				.orElseThrow(() -> new RuntimeException("Payment Details not found for header id: " + invoiceHeaderId));
	}

	public PaymentDetailsEntity calculateSummary(Long headerId) {

		InvoiceHeaderEntity header = invoiceHeaderRepo.findById(headerId)
				.orElseThrow(() -> new RuntimeException("Invoice Header not found"));

		String stateName = "";

		String type = header.getTypeOfInvoiceHeader() != null ? header.getTypeOfInvoiceHeader().toUpperCase() : "";
		if ("PURCHASE".equals(type)) {
			if (header.getSupplier() != null && header.getSupplier().getState() != null) {
				stateName = header.getSupplier().getState().getStateName();
			}
		}

		else if ("SALES".equals(type)) {
			if (header.getCustomer() != null && header.getCustomer().getState() != null) {
				stateName = header.getCustomer().getState().getStateName();
			}
		}
		boolean isSameState = "tamilnadu".equalsIgnoreCase(stateName) || "Tamil Nadu".equalsIgnoreCase(stateName)
				|| "TamilNadu".equalsIgnoreCase(stateName) || "Tamilnadu".equalsIgnoreCase(stateName);

		List<InvoiceDetailsEntity> items = invoiceDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(headerId);

		BigDecimal grossAmount = BigDecimal.ZERO;
		BigDecimal cgst = BigDecimal.ZERO;
		BigDecimal sgst = BigDecimal.ZERO;
		BigDecimal igst = BigDecimal.ZERO;

		for (InvoiceDetailsEntity item : items) {
			BigDecimal OneItemGrossAmount = item.getAmount().multiply(BigDecimal.valueOf(item.getQuantity()));

			grossAmount = grossAmount.add(OneItemGrossAmount);
			BigDecimal OneItemTaxAmt = OneItemGrossAmount.multiply(BigDecimal.valueOf(item.getTax()))
					.divide(BigDecimal.valueOf(100));

			if (isSameState) {
				BigDecimal half = OneItemTaxAmt.divide(BigDecimal.valueOf(2));
				cgst = cgst.add(half);
				sgst = sgst.add(half);
			} else {
				igst = igst.add(OneItemTaxAmt);
			}
		}
		BigDecimal totalGst = cgst.add(sgst).add(igst);
		BigDecimal netTotal = grossAmount.add(totalGst);

//	 
		Optional<PaymentDetailsEntity> paymentOpt = paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(headerId);
//		 

//		boolean isNew = (paymentOpt.isPresent());
//
//		if (isNew) {
//			payment = new PaymentDetailsEntity();
//			payment.setInvoiceHeader(header);
//			payment.setAdvance(BigDecimal.ZERO);
//		}
		PaymentDetailsEntity payment = paymentOpt.orElseGet(() -> {
			PaymentDetailsEntity newPayment = new PaymentDetailsEntity();
			newPayment.setInvoiceHeader(header);
			newPayment.setAdvance(BigDecimal.ZERO);
			return newPayment;
		});
		payment.setGrossAmount(grossAmount);
		payment.setCgst(cgst);
		payment.setSgst(sgst);
		payment.setIgst(igst);
		payment.setTotalGst(totalGst);
		payment.setNetTotal(netTotal);

//		BigDecimal totalPaid = calculateTotalPaid(headerId, header.getTypeOfInvoiceHeader());
		payment.setAdvance(BigDecimal.ZERO);
		payment.setBalanceAmount(netTotal.subtract(payment.getAdvance()));

//		payment.setBalanceAmount(netTotal.subtract(totalPaid));
		payment.setTypeofPaymentDetails(header.getTypeOfInvoiceHeader());

		return paymentDetailsRepo.save(payment);

	}

	public Map<String, Object> calculateSummaryPreview(Long headerId) {

		InvoiceHeaderEntity header = invoiceHeaderRepo.findById(headerId)
				.orElseThrow(() -> new RuntimeException("Invoice Header not found"));

		String stateName = "";

		String type = header.getTypeOfInvoiceHeader() != null ? header.getTypeOfInvoiceHeader().toUpperCase() : "";
		if ("PURCHASE".equals(type)) {
			if (header.getSupplier() != null && header.getSupplier().getState() != null) {
				stateName = header.getSupplier().getState().getStateName();
			}
		}

		else if ("SALES".equals(type)) {
			if (header.getCustomer() != null && header.getCustomer().getState() != null) {
				stateName = header.getCustomer().getState().getStateName();
			}
		}
//		boolean isSameState = "tamilnadu".equalsIgnoreCase(stateName);

		boolean isSameState = "tamilnadu".equalsIgnoreCase(stateName) || "Tamil Nadu".equalsIgnoreCase(stateName)
				|| "TamilNadu".equalsIgnoreCase(stateName) || "Tamilnadu".equalsIgnoreCase(stateName);

		List<InvoiceDetailsEntity> items = invoiceDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(headerId);

		BigDecimal grossAmount = BigDecimal.ZERO;
		BigDecimal cgst = BigDecimal.ZERO;
		BigDecimal sgst = BigDecimal.ZERO;
		BigDecimal igst = BigDecimal.ZERO;

		for (InvoiceDetailsEntity item : items) {
			BigDecimal OneItemGrossAmount = item.getAmount().multiply(BigDecimal.valueOf(item.getQuantity()));
//			BigDecimal OneItemGrossAmount = item.getBuyingPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

			grossAmount = grossAmount.add(OneItemGrossAmount);
			BigDecimal OneItemTaxAmt = OneItemGrossAmount.multiply(BigDecimal.valueOf(item.getTax()))
					.divide(BigDecimal.valueOf(100));

			if (isSameState) {
				BigDecimal half = OneItemTaxAmt.divide(BigDecimal.valueOf(2));
				cgst = cgst.add(half);
				sgst = sgst.add(half);
			} else {
				igst = igst.add(OneItemTaxAmt);
			}
		}
		BigDecimal totalGst = cgst.add(sgst).add(igst);
		BigDecimal netTotal = grossAmount.add(totalGst);
		Map<String, Object> response = new HashMap<>();

		response.put("invoiceHeaderId", headerId);
		response.put("grossAmount", grossAmount);
		response.put("cgst", cgst);
		response.put("sgst", sgst);
		response.put("igst", igst);
		response.put("totalGst", totalGst);
		response.put("netTotal", netTotal);

		BigDecimal advance = BigDecimal.ZERO;
		response.put("advance", BigDecimal.ZERO);
		response.put("balanceAmount", netTotal.subtract(advance));
		response.put("typeofPaymentDetails", header.getTypeOfInvoiceHeader());

		return response;

	}

}
