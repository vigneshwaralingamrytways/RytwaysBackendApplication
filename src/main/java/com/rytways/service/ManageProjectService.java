package com.rytways.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.Conditions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.rytways.helper.NumberToWords;
import com.rytways.model.ManageProject;
import com.rytways.model.PaymentDetailsEntity;
import com.rytways.model.ProjectBillEntity;
import com.rytways.model.ProjectProposalItemEntity;
import com.rytways.model.TermsAndConditions;
import com.rytways.repository.InvoiceHeaderRepo;
import com.rytways.repository.ManageProjectRepo;
import com.rytways.repository.PaymentDetailsRepo;
import com.rytways.repository.ProjectBillRepo;
import com.rytways.repository.ProjectProposalItemRepo;
import com.rytways.repository.TermsAndConditionsRepo;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;

@Service
public class ManageProjectService {

	@Autowired
	ManageProjectRepo repo;
	@Autowired
	TermsAndConditionsRepo termsAndConditionsRepo;
	@Autowired
	NumberToWords numberToWords;
	@Autowired
	InvoiceHeaderRepo invoiceHeaderRepo;
	@Autowired
	private InvoiceHeaderService invoiceHeaderService;
	@Autowired
	PaymentDetailsRepo paymentRepo;
	@Autowired
	ProjectBillRepo projectBillRepo;
	@Autowired
	private ProjectProposalItemRepo itemRepo;
	@Value("${upload.path}")
	private String uploadPath;
	@Autowired
	ProjectBillService projectBillService;

	public List<ManageProject> getall() {

		return repo.findAll(Sort.by(Sort.Direction.DESC, "projectEnquiryDate"));
	}

	public ManageProject create(ManageProject project) {
		if (project.getProjectEnquiryDate() != null) {
			project.setQuatationReferenceNo(generateQuotationReference(project.getProjectEnquiryDate()));
		}
		if (project.getProjectStartDate().compareTo(project.getProjectEndDate()) > 0) {
			throw new RuntimeException("ProjectStartDate is Greater Than  ProjectEndDate");
		}
		project.setQuatationDate(project.getProjectEnquiryDate());
		project.setStatusId(1l);
		project.setBalanceAmount(project.getProjectValue());
		return repo.save(project);
	}

	public void delete(long id) {
		Optional<ManageProject> Project = repo.findById(id);
		List<ProjectBillEntity> bills = projectBillRepo.findByProjectId(id);
		for (ProjectBillEntity bill : bills) {
			projectBillService.deleteBill(bill);

		}
		List<ProjectProposalItemEntity> propsals = itemRepo.getItemsByProjectId(id);
		for (ProjectProposalItemEntity proposal : propsals) {
			itemRepo.deleteById(proposal.getProjectProposalItemId());
		}

		repo.deleteById(id);
	}

	public ProjectBillEntity createBill(Long projectId, Long invoiceHeaderId, BigDecimal utilizedAmount) {
		ManageProject project = repo.findById(projectId)
				.orElseThrow(() -> new RuntimeException("Project not found with this id:" + projectId));

		Optional<PaymentDetailsEntity> paymentOpt = paymentRepo.findByInvoiceHeader_InvoiceHeaderId(invoiceHeaderId);
		PaymentDetailsEntity payment=paymentOpt.get();
		
		if (payment == null) {
			throw new RuntimeException("Payment not found for invoiceHeaderId: " + invoiceHeaderId);
		}

		if (payment.getBalanceAmount().compareTo(utilizedAmount) < 0) {
			throw new RuntimeException(
					"Utilized amount exceeds available Invoice Balance (" + payment.getBalanceAmount() + ")");
		}

		BigDecimal currentTotalInvoiced = project.getInvoicedAmount() != null
				? BigDecimal.valueOf(project.getInvoicedAmount())
				: BigDecimal.ZERO;

		BigDecimal newProjectInvoicedTotal = currentTotalInvoiced.add(utilizedAmount);

		if (newProjectInvoicedTotal.compareTo(BigDecimal.valueOf(project.getProjectValue())) > 0) {
			throw new RuntimeException(
					"Total Invoiced amount exceeds Project Value (" + project.getProjectValue() + ")");
		}

		project.setInvoicedAmount(newProjectInvoicedTotal.doubleValue());
		project.setBalanceAmount(
				BigDecimal.valueOf(project.getProjectValue()).subtract(newProjectInvoicedTotal).doubleValue());
		repo.save(project);

		BigDecimal paymentUtilized = payment.getUtilizedAmount() != null ? payment.getUtilizedAmount()
				: BigDecimal.ZERO;
		payment.setUtilizedAmount(paymentUtilized.add(utilizedAmount));

		if (payment.getUtilizedAmount().compareTo(payment.getNetTotal()) > 0) {
			throw new RuntimeException("Total Utilized amount exceeds Invoice Net Total");
		}

		payment.setBalanceAmount(payment.getBalanceAmount().subtract(utilizedAmount));
		paymentRepo.save(payment);

		ProjectBillEntity bill = new ProjectBillEntity();
		bill.setProjectId(projectId);
		bill.setInvoiceHeaderId(invoiceHeaderId);
		bill.setUtilizedAmount(utilizedAmount);

		return projectBillRepo.save(bill);
	}

//	public List<Map<String, Object>> getBill(Long projectId) {
//		InvoiceHeaderEntity invoiceHeader = repo.findById(projectId).get().getInvoiceHeader();
//		PaymentDetailsEntity payment = paymentRepo
//				.findByInvoiceHeader_InvoiceHeaderId(invoiceHeader.getInvoiceHeaderId());
//		Map<String, Object> map = new HashMap<>();
//		map.put("invoiceHeader", invoiceHeader);
//		map.put("paymentDetails", payment);
//		List listBill = new ArrayList<>();
//		listBill.add(map);
//		return listBill;
//
//	}

	public ManageProject renewalProjectAmc(Long projectId, LocalDate amcStartDate, LocalDate renewalDate,
			LocalDate amcEndDate, Double projectValueNew) {
		ManageProject project = repo.findById(projectId)
				.orElseThrow(() -> new RuntimeException("Project not found with this id:" + projectId));
		project.setProjectStartDate(amcStartDate);
		project.setProjectEndDate(amcEndDate);
		project.setProjectValue(projectValueNew);
		project.setRenewalDate(renewalDate);

		if (renewalDate != null) {
			String newQuotationRef = generateQuotationReference(project.getQuatationDate());

			project.setQuatationReferenceNo(newQuotationRef);
		}
		return repo.save(project);
	}

	public ManageProject update(Long id, ManageProject req) {

		ManageProject existing = repo.findById(id).orElseThrow(() -> new RuntimeException("Project not found"));

		if (req.getProjectStartDate().compareTo(req.getProjectEndDate()) > 0) {
			throw new RuntimeException("ProjectStartDate is Greater Than  ProjectEndDate");
		}
		if (req.getQuatationDate() != null) {
			req.setQuatationReferenceNo(generateQuotationReference(req.getQuatationDate()));
		}

		existing.setProjectEnquiryDate(req.getProjectEnquiryDate());
		existing.setProjectName(req.getProjectName());
		existing.setProjectDescription(req.getProjectDescription());
		existing.setProjectValue(req.getProjectValue());
		existing.setInvoicedAmount(req.getInvoicedAmount());
		existing.setProjectStartDate(req.getProjectStartDate());
		existing.setProjectEndDate(req.getProjectEndDate());

		existing.setCustomerId(req.getCustomerId());
		existing.setProjectCategoryId(req.getProjectCategoryId());
		existing.setProjectTypeId(req.getProjectTypeId());
		existing.setStatusId(req.getStatusId());

		return repo.save(existing);
	}

	public ManageProject addScopeOfWork(Long id, String scopeOfWork, String paymentTerms, String notes,
			String dateStr) {

		ManageProject project = repo.findById(id)
				.orElseThrow(() -> new RuntimeException("Project not found with id: " + id));

		project.setScopeOfWork(scopeOfWork);
		if (dateStr != null && !dateStr.isEmpty()) {
			project.setQuatationDate(LocalDate.parse(dateStr));
		}
//		 project.setQuatationDate(null);

		project.setPaymentTerms(paymentTerms);

		project.setNotes(notes);
		String queationRefNo = generateQuotationReference(project.getQuatationDate());
		project.setQuatationReferenceNo(queationRefNo);

		return repo.save(project);
	}

	// public ResponseEntity<byte[]> generateProposalPdf(@PathVariable Long
	// projectId) {
//		try {
//			ManageProjectEntity project = repo.findById(projectId)
//					.orElseThrow(() -> new RuntimeException("Project not found with id: " + projectId));
//
//			List<ProjectProposalItemEntity> items = itemRepo.getItemsByProjectId(projectId);
//
//			Map<String, Object> parameters = new HashMap<>();
//			parameters.put("projectName", project.getProjectName());
//			parameters.put("customerName", project.getCustomer().getCustomerName());
//			parameters.put("emailId", "lakshmie@rytways.com");
//			parameters.put("url", "www.rytways.com");
//			parameters.put("proposalDate", new Date());
//			parameters.put("scopeOfWork", project.getScopeOfWork());
//
//			JRBeanCollectionDataSource itemDataSource = new JRBeanCollectionDataSource(items);
//			
//			
//			parameters.put("ItemDataSource", itemDataSource);
//			InputStream report1 = getClass().getResourceAsStream("static/project_proposal_1.jrxml");
//			InputStream report2 = getClass().getResourceAsStream("static/project_proposal_2.jrxml");
//			InputStream report3 = getClass().getResourceAsStream("static/project_proposal_3.jrxml");
//
//			JasperReport jasperReport1 = JasperCompileManager.compileReport(report1);
//			JasperReport jasperReport2 = JasperCompileManager.compileReport(report2);
//			JasperReport jasperReport3 = JasperCompileManager.compileReport(report3);
//
//			JasperPrint print1 = JasperFillManager.fillReport(jasperReport1, parameters, new JREmptyDataSource());
//			JasperPrint print2 = JasperFillManager.fillReport(jasperReport2, parameters, new JREmptyDataSource());
//			JasperPrint print3 = JasperFillManager.fillReport(jasperReport3, parameters, itemDataSource);
//
//			List<JasperPrint> prints = Arrays.asList(print1, print2, print3);
//
//			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
//			JRPdfExporter exporter = new JRPdfExporter();
//			exporter.setExporterInput(SimpleExporterInput.getInstance(prints));
//			exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));
//			exporter.exportReport();
//
//			return ResponseEntity.ok()
//					.header(HttpHeaders.CONTENT_DISPOSITION,
//							"attachment; filename=Proposal_" + project.getProjectName() + ".pdf")
//					.contentType(MediaType.APPLICATION_PDF).body(outputStream.toByteArray());
//
//		} catch (Exception e) {
//			return ResponseEntity.internalServerError().build();
//		}
//	}

	public ResponseEntity<byte[]> generateProposalPdf(Long projectId) {
		try {
			ManageProject project = repo.findById(projectId)
					.orElseThrow(() -> new RuntimeException("Project not found with id: " + projectId));

			List<ProjectProposalItemEntity> items = itemRepo.findAll().stream()
					.filter(i -> i.getProjectId().equals(projectId)).collect(Collectors.toList());

			Map<String, Object> parameters = new HashMap<>();
			parameters.put("projectName", project.getProjectName().toUpperCase());
			parameters.put("customerName",
					project.getCustomer() != null ? project.getCustomer().getCustomerName().toUpperCase() : "");
			parameters.put("customerCity", project.getCustomer().getCity());
			parameters.put("emailId", "lakshmie@rytways.com");
			parameters.put("url", "www.rytways.com");
			parameters.put("proposalDate",
					project.getQuatationDate() != null ? java.sql.Date.valueOf(project.getQuatationDate()) : null);
			parameters.put("scopeOfWork", project.getScopeOfWork());
//			parameters.put("paymentTerms", " Payment");
			parameters.put("quotationRefNo", project.getQuatationReferenceNo());
			Optional<TermsAndConditions> terms = termsAndConditionsRepo.findById(1L);

			parameters.put("taxesTerms", terms.get().getTaxesAndDuties());
			parameters.put("orderTerms", terms.get().getOrder());
			parameters.put("paymentTerms", project.getPaymentTerms());
			parameters.put("cancellationTerms", terms.get().getCancellations());
			parameters.put("notes", project.getNotes());

			double totalAmount = items.stream().mapToDouble(ProjectProposalItemEntity::getAmount).sum();

			String totalInWords = NumberToWords.convertAmount(totalAmount);

			parameters.put("totalInWords", totalInWords);
			byte[] logoBytes = null;

			InputStream logoStream = getClass().getResourceAsStream("/static/logo.png");
			InputStream logoStream2 = getClass().getResourceAsStream("/static/logo.png");
			InputStream logoStream3 = getClass().getResourceAsStream("/static/logo.png");
			InputStream logoStream4 = getClass().getResourceAsStream("/static/logo.png");

			parameters.put("logo1", logoStream2);
			parameters.put("logo2", logoStream3);
			parameters.put("logo3", logoStream4);
//			InputStream logoStream2 = getClass().getResourceAsStream("/static/logo.png");
//			parameters.put("logoImage1", logoStream2);
			if (logoStream != null) {
				parameters.put("logoImage", logoStream);
			} else {

				System.out.println("  logo.png not found in /static/");
			}

			JRBeanCollectionDataSource itemDataSource = new JRBeanCollectionDataSource(items);
			parameters.put("ItemDataSource", itemDataSource);

			InputStream report1 = getClass().getResourceAsStream("/static/project_proposal_1.jrxml");
			InputStream report2 = getClass().getResourceAsStream("/static/project_proposal_2.jrxml");
			InputStream report3 = getClass().getResourceAsStream("/static/project_proposal_3.jrxml");

			JasperReport jasperReport1 = JasperCompileManager.compileReport(report1);
			JasperReport jasperReport2 = JasperCompileManager.compileReport(report2);
			JasperReport jasperReport3 = JasperCompileManager.compileReport(report3);

			JasperPrint print1 = JasperFillManager.fillReport(jasperReport1, parameters, new JREmptyDataSource());
			JasperPrint print2 = JasperFillManager.fillReport(jasperReport2, parameters, new JREmptyDataSource());
			JasperPrint print3 = JasperFillManager.fillReport(jasperReport3, parameters, new JREmptyDataSource());

			List<JasperPrint> prints = Arrays.asList(print1, print2, print3);

			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			JRPdfExporter exporter = new JRPdfExporter();
			exporter.setExporterInput(SimpleExporterInput.getInstance(prints));
			exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));
			exporter.exportReport();

			byte[] pdfBytes = outputStream.toByteArray();

			File directory = new File(uploadPath);
			if (!directory.exists()) {
				directory.mkdirs();
			}

			String safeProjectName = project.getProjectName().replaceAll("\\s+", "_");
			String fileName = "Proposal_" + safeProjectName + ".pdf";
			File serverFile = new File(directory, fileName);

			try (FileOutputStream fos = new FileOutputStream(serverFile)) {
				fos.write(pdfBytes);
			}

			return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
					.contentType(MediaType.APPLICATION_PDF).body(pdfBytes);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.internalServerError().build();
		}
	}

	public String generateQuotationReference(LocalDate enquiryDate) {

		int year = enquiryDate.getYear();
		int month = enquiryDate.getMonthValue();

		int startYear;
		int endYear;

		if (month >= 4) {
			startYear = year;
			endYear = year + 1;
		} else {
			startYear = year - 1;
			endYear = year;
		}
		int shortEndYear = endYear % 100;

		String financialYear = String.format("%d%02d", startYear, shortEndYear);

		ManageProject lastProject = repo
				.findTopByQuatationReferenceNoStartingWithOrderByQuatationReferenceNoDesc(financialYear);

		int nextSeq = 1;

		if (lastProject != null && lastProject.getQuatationReferenceNo() != null) {
			String lastRef = lastProject.getQuatationReferenceNo();

			String seq = lastRef.substring(lastRef.lastIndexOf("-") + 1);
			nextSeq = Integer.parseInt(seq) + 1;
		}

		return financialYear + "-" + String.format("%03d", nextSeq);
	}

}
