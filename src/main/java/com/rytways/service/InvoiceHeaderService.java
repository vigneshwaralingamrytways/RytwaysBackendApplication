package com.rytways.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.helper.NumberToWords;
import com.rytways.model.CompanyBankAccountsEntity;
import com.rytways.model.CompanyMaster;
import com.rytways.model.InvoiceDetailsEntity;
import com.rytways.model.InvoiceHeaderEntity;
import com.rytways.model.MakePaymentEntity;
import com.rytways.model.ManageCustomerEntity;
import com.rytways.model.PaymentDetailsEntity;
import com.rytways.model.StatusMaster;
import com.rytways.repository.CompanyBankAccountsRepository;
import com.rytways.repository.CompanyMasterRepo;
import com.rytways.repository.InvoiceHeaderRepo;
import com.rytways.repository.MakePaymentRepo;
import com.rytways.repository.ManageCustomerRepo;
import com.rytways.repository.ManageExpenseRepo;
import com.rytways.repository.PaymentDetailsRepo;
import com.rytways.repository.StatusMasterRepo;
import com.rytways.specifications.InvoiceHeaderSpec;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
@Transactional
public class InvoiceHeaderService {

	@Autowired
	InvoiceHeaderRepo invoiceHeaderRepo;
	@Autowired
	ManageExpenseRepo expenseRepo;
	@Autowired
	private ManageCustomerRepo manageCustomerRepo;
	@Autowired
	StatusMasterRepo statusmasterrepo;
	@Autowired
	PaymentDetailsRepo paymentDetailsRepo;
	@Autowired
	PaymentDetailsService paymentDetailsService;
	@Autowired
	MakePaymentRepo makePaymentRepo;
	@Autowired
	CompanyMasterRepo companyMasterRepo;

	@Autowired
	NumberToWords numberToWords;

	@Autowired
	CompanyBankAccountsRepository companyBankAccountsRepo;
	@Autowired
	MakePaymentService makePaymentService;

	public List<InvoiceHeaderEntity> getAllInvoiceHeader() {

		return invoiceHeaderRepo.findAll();
	}

	public Map<String, List<Map<String, Object>>> getGstFilteredSummaryData(LocalDate fromDate, LocalDate toDate) {
		Specification<InvoiceHeaderEntity> salesSpec = Specification
				.where(InvoiceHeaderSpec.invoiceTypeOfHeaderLike("SALES"))
				.and(InvoiceHeaderSpec.invoiceDateFrom(fromDate)).and(InvoiceHeaderSpec.invoiceDateTo(toDate))
				.and(InvoiceHeaderSpec.excludeCanceledInvoices());
		List<InvoiceHeaderEntity> salesData = invoiceHeaderRepo.findAll(salesSpec,
				Sort.by(Sort.Direction.DESC, "invoiceDate"));

		Specification<InvoiceHeaderEntity> purchaseSpec = Specification
				.where(InvoiceHeaderSpec.invoiceTypeOfHeaderLike("PURCHASE"))
				.and(InvoiceHeaderSpec.invoiceDateFrom(fromDate)).and(InvoiceHeaderSpec.invoiceDateTo(toDate));
		List<InvoiceHeaderEntity> purchaseData = invoiceHeaderRepo.findAll(purchaseSpec,
				Sort.by(Sort.Direction.DESC, "invoiceDate"));

		List<Map<String, Object>> formattedSales = salesData.stream().map(header -> {
			Map<String, Object> map = new HashMap<>();
			map.put("invoiceHeader", header);
			map.put("invoiceDetails",
					header.getInvoiceDetails() != null && !header.getInvoiceDetails().isEmpty()
							? header.getInvoiceDetails()
							: null);

			Optional<PaymentDetailsEntity> pDetails = paymentDetailsRepo
					.findByInvoiceHeader_InvoiceHeaderId(header.getInvoiceHeaderId());
			map.put("paymentDetails", pDetails.orElse(null));

			List<MakePaymentEntity> history = makePaymentRepo.findByHeaderId(header.getInvoiceHeaderId());
			map.put("makePayment", !history.isEmpty() ? history.get(history.size() - 1) : null);
			return map;
		}).collect(Collectors.toList());

		List<Map<String, Object>> formattedPurchases = purchaseData.stream().map(header -> {
			Map<String, Object> map = new HashMap<>();
			map.put("invoiceHeader", header);
			map.put("invoiceDetails",
					header.getInvoiceDetails() != null && !header.getInvoiceDetails().isEmpty()
							? header.getInvoiceDetails()
							: null);

			Optional<PaymentDetailsEntity> pDetails = paymentDetailsRepo
					.findByInvoiceHeader_InvoiceHeaderId(header.getInvoiceHeaderId());
			map.put("paymentDetails", pDetails.orElse(null));
			return map;
		}).collect(Collectors.toList());

		Map<String, List<Map<String, Object>>> finalResult = new HashMap<>();
		finalResult.put("sales", formattedSales);
		finalResult.put("purchases", formattedPurchases);
		return finalResult;
	}

	public List<Map<String, Object>> searchInvoices( String  typeOfHeader ,LocalDate fromDate, LocalDate toDate) {

		Specification<InvoiceHeaderEntity> spec = Specification.where
				(InvoiceHeaderSpec.invoiceDateFrom(fromDate)).and(InvoiceHeaderSpec.invoiceDateTo(toDate))
				.and(InvoiceHeaderSpec.invoiceTypeOfHeaderLike(typeOfHeader))
				.and(InvoiceHeaderSpec.excludeCanceledInvoices());
		Sort sort = Sort.by(Sort.Direction.DESC, "invoiceDate");

		List<InvoiceHeaderEntity> list = invoiceHeaderRepo.findAll(spec,sort);

		List<Map<String, Object>> result = new ArrayList<>();

		for (InvoiceHeaderEntity header : list) {
		    Map<String, Object> map = new HashMap<>();

		    map.put("invoiceHeader", header);
		    map.put("invoiceDetails", header.getInvoiceDetails());

		    map.put("paymentDetails",
		        paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(header.getInvoiceHeaderId())
		                          .orElse(null));

		    map.put("makePayment",
		        makePaymentRepo.findByHeaderId(header.getInvoiceHeaderId()));

		    result.add(map);
		}

		return result;
//		return invoiceHeaderRepo.findAll(spec, sort);
	}

	// getall header,Invoicedetails,paymentDetail,makePayment
	public List<Map<String, Object>> getAllInvoiceHeaderByTypeOfHeader(String typeOfHeader, String isFilter) {
		List<InvoiceHeaderEntity> listOfData = null;
		if (isFilter.equalsIgnoreCase("NO")) {
			listOfData = invoiceHeaderRepo.findAllByInvoiceTypeAndCurrentMonth(typeOfHeader);

		} else {
			listOfData = invoiceHeaderRepo.findByTypeOfInvoiceHeader(typeOfHeader);
		}

		List<Map<String, Object>> resultList = new ArrayList<>();

		for (InvoiceHeaderEntity header : listOfData) {

			if (header.getStatus() != null && "Cancel".equalsIgnoreCase(header.getStatus().getStatusName())) {
				continue;
			}
			Map<String, Object> map = new HashMap<>();
			Long headerId = header.getInvoiceHeaderId();

			map.put("invoiceHeader", header);

			List<InvoiceDetailsEntity> invoiceDetails = header.getInvoiceDetails();
			boolean hasInvoiceDetails = invoiceDetails != null && !invoiceDetails.isEmpty();
			map.put("invoiceDetails", hasInvoiceDetails ? invoiceDetails : null);

			Optional<PaymentDetailsEntity> paymentDetails = null;
			try {
				paymentDetails = paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(headerId);
			} catch (Exception e) {
				paymentDetails = null;
			}
			map.put("paymentDetails", paymentDetails);
//			map.put("paymentDetails", paymentDetails);

			List<MakePaymentEntity> paymentHistory = makePaymentRepo.findByHeaderId(headerId);

			if (!paymentHistory.isEmpty()) {
				map.put("makePayment", paymentHistory.get(paymentHistory.size() - 1));
			} else {
				map.put("makePayment", null);
			}
//
//			String paymentStatus = null;
//			if (paymentDetails != null) {
//				paymentStatus = "Not Received";
//				BigDecimal netTotal = paymentDetails.getNetTotal() != null ? paymentDetails.getNetTotal()
//						: BigDecimal.ZERO;
//				BigDecimal balance = netTotal;
//
//				if (latestPayment != null && latestPayment.getBalanceAmount() != null) {
//					balance = latestPayment.getBalanceAmount();
//				}
//
//				if (netTotal.compareTo(BigDecimal.ZERO) > 0) {
//					if (balance.compareTo(BigDecimal.ZERO) <= 0) {
//						paymentStatus = "Received";
//					} else if (balance.compareTo(netTotal) < 0) {
//						paymentStatus = "Partly Received";
//					}
//				}
//			}
//			map.put("status", paymentStatus);

			resultList.add(map);
		}
		return resultList;
	}

	public List<Map<String, Object>> getAllInvoiceHeaderByCustomer(Long customerId) {
		String typeOfHeader = "SALES";
		List<InvoiceHeaderEntity> listOfData = invoiceHeaderRepo
				.findByTypeOfInvoiceHeaderAndCustomer_CustomerId(typeOfHeader, customerId);
		List<InvoiceHeaderEntity> filteredList = listOfData.stream()
				.filter(invoice -> invoice.getPaymentDetails() != null
						&& invoice.getPaymentDetails().getBalanceAmount() != null
						&& invoice.getPaymentDetails().getBalanceAmount().compareTo(BigDecimal.ZERO) > 0)
				.collect(Collectors.toList());
		List<Map<String, Object>> resultList = new ArrayList<>();

		for (InvoiceHeaderEntity header : filteredList) {
			Map<String, Object> map = new HashMap<>();
			Long headerId = header.getInvoiceHeaderId();

			map.put("invoiceHeader", header);

			List<InvoiceDetailsEntity> invoiceDetails = header.getInvoiceDetails();
			map.put("invoiceDetails", (invoiceDetails != null && !invoiceDetails.isEmpty()) ? invoiceDetails : null);

			Optional<PaymentDetailsEntity> paymentDetails = null;
//			 PaymentDetailsEntity paymentDetails=paymentDetailsOpt.get();

			try {
				paymentDetails = paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(headerId);
			} catch (Exception e) {
				paymentDetails = null;
			}
			map.put("paymentDetails", paymentDetails);

			MakePaymentEntity latestPayment = null;
			if (paymentDetails != null) {
				try {
					List<MakePaymentEntity> paymentHistory = makePaymentRepo.findByHeaderIdAndPaymentType(headerId,
							typeOfHeader);

					if (paymentHistory != null && !paymentHistory.isEmpty()) {
						latestPayment = paymentHistory.get(paymentHistory.size() - 1);
//						if (paymentDetails.getNetTotal() != null) {
//							latestPayment.setNetTotal(paymentDetails.getNetTotal());
//						}
					}
				} catch (Exception e) {
					latestPayment = null;
				}
			}
			map.put("makePayment", latestPayment);

			String paymentStatus = "Not Received";
			if (paymentDetails != null) {
				BigDecimal netTotal = (paymentDetails.get().getNetTotal() != null) ? paymentDetails.get().getNetTotal()
						: BigDecimal.ZERO;
				BigDecimal balance = netTotal;

				if (latestPayment != null && latestPayment.getBalanceAmount() != null) {
					balance = latestPayment.getBalanceAmount();
				}

				if (netTotal.compareTo(BigDecimal.ZERO) > 0) {
					if (balance.compareTo(BigDecimal.ZERO) <= 0) {
						paymentStatus = "Received";
					} else if (balance.compareTo(netTotal) < 0) {
						paymentStatus = "Partly Received";
					}
				}
			}
			map.put("status", paymentStatus);

			resultList.add(map);
		}
		return resultList;
	}

	public List<Map<String, Object>> getAllInvoiceHeaderByTypeOfHeader1(String typeOfHeader) {
		List<InvoiceHeaderEntity> listOfData = invoiceHeaderRepo.findByTypeOfInvoiceHeader(typeOfHeader);
//
//		System.out.println(listOfData);
//		return listOfData;
		List<Map<String, Object>> resultList = new ArrayList<>();

		for (InvoiceHeaderEntity header : listOfData) {

			Map<String, Object> map = new HashMap<>();
			Long headerId = header.getInvoiceHeaderId();

//		InvoiceHeaderEntity header = invoiceHeaderRepo.findById(headerId)
//	            .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + headerId));
//		
			map.put("invoiceHeader", header);
			map.put("invoiceDetails", header.getInvoiceDetails());
//		PaymentDetailsEntity paymentDetails = paymentDetailsRepo.findByInvoiceHeaderId(headerId)
//	            .orElse(null);
			Optional<PaymentDetailsEntity> paymentDetails = paymentDetailsRepo
					.findByInvoiceHeader_InvoiceHeaderId(headerId);
//					.orElseThrow(() -> new RuntimeException("Payment Details not found for header id: " + headerId));

//			PaymentDetailsEntity paymentDetails = null;
//
//			if (paymentList != null && !paymentList.isEmpty()) {
//				paymentDetails = paymentList.get(0);
//			}
			map.put("paymentDetails", paymentDetails);
			String type = header.getTypeOfInvoiceHeader();
			List<MakePaymentEntity> paymentHistory = makePaymentRepo.findByHeaderIdAndPaymentType(headerId, type);

//			for(MakePaymentEntity p:paymentHistory) {
//				p.setNetTotal(paymentDetails.getNetTotal());
//			}
//			map.put("makePayment", paymentHistory);
			MakePaymentEntity latestPayment = null;

			if (!paymentHistory.isEmpty()) {
				latestPayment = paymentHistory.get(paymentHistory.size() - 1);
//				latestPayment.setNetTotal(paymentDetails.getNetTotal());
			}
			map.put("makePayment", latestPayment);

			String paymentStatus = "Not Received";
			BigDecimal netTotal = paymentDetails.get().getNetTotal() != null ? paymentDetails.get().getNetTotal()
					: BigDecimal.ZERO;
			BigDecimal balance = netTotal;
			if (latestPayment != null && latestPayment.getBalanceAmount() != null) {
				balance = latestPayment.getBalanceAmount();
			}
			if (netTotal.compareTo(BigDecimal.ZERO) > 0) {
				if (balance.compareTo(BigDecimal.ZERO) <= 0) {
					paymentStatus = "Received";
				} else if (balance.compareTo(netTotal) < 0) {
					paymentStatus = "Partly Received";
				}

			}
			map.put("status", paymentStatus);
			resultList.add(map);
		}
		return resultList;
	}

	public InvoiceHeaderEntity createInvoiceHeader(InvoiceHeaderEntity header) {

// 

		String type = header.getTypeOfInvoiceHeader();
		if (type != null) {
			if (type.equalsIgnoreCase("SALES")) {
				header.setSupplier(null);
				header.setSupplierId(null);
				String typePrefix = header.getInvoiceTypeName().substring(0, 1).toUpperCase();
				String financialYear = getFinancialYear();

//				String prefix = typePrefix + financialYear + customerPart;

				String lastInvoiceNo = invoiceHeaderRepo.findMaxInvoiceByYear(financialYear);
				int nextNumber = 1;

				if (lastInvoiceNo != null) {
//					 
					try {
						String numericPart = lastInvoiceNo.substring(lastInvoiceNo.length() - 3);
						nextNumber = Integer.parseInt(numericPart) + 1;
					} catch (Exception e) {
						nextNumber = 1;
					}
				}

				Optional<ManageCustomerEntity> cust = manageCustomerRepo.findById(header.getCustomerId());

				String customerCode = cust.get().getCustomerCode();
				if (customerCode.isEmpty()) {
					customerCode = "TEST";
				}
				String customerPart = customerCode.length() >= 3 ? customerCode.substring(0, 3).toUpperCase()
						: customerCode.toUpperCase();
				String runningNo = String.format("%03d", nextNumber);

//				String invoiceNo = prefix + customerPart + runningNo;

//				header.setInvoiceNo(invoiceNo); 
				header.setInvoiceNo(typePrefix + financialYear + customerPart + runningNo);
			} else if (type.equalsIgnoreCase("PURCHASE")) {
				header.setCustomer(null);
				header.setCustomerId(null);
			}
		}
		if (header.getStatusId() == 0) {
			header.setStatusId(24L);
		}

		if (invoiceHeaderRepo.existsByInvoiceNo(header.getInvoiceNo())) {
			throw new RuntimeException("Invoice Number '" + header.getInvoiceNo() + "' already exists.");
		}
		return invoiceHeaderRepo.save(header);

	}

	public String getFinancialYear() {
		LocalDate today = LocalDate.now();
		int year = today.getYear();

		int startYear;
		int endYear;

		if (today.getMonthValue() < 4) {
			startYear = year - 1;
			endYear = year;
		} else {
			startYear = year;
			endYear = year + 1;
		}
		return String.format("%02d%02d", (startYear % 100), (endYear % 100));
	}

	public String deleteInvoiceHeader(Long invoiceHeaderid) {
//		paymentDetailsRepo.delete
		InvoiceHeaderEntity existing = invoiceHeaderRepo.findById(invoiceHeaderid)
				.orElseThrow(() -> new RuntimeException("Invoice not found with id: " + invoiceHeaderid));

//		existing.getp

//		Optional<PaymentDetailsEntity> payment = paymentDetailsService.getPaymentByInvoiceHeaderId(id);
//
//		PaymentDetailsEntity payments = paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(invoiceHeaderid);
////		if (!payments.isEmpty()) {
//
//		paymentDetailsRepo.deleteById(payments.getPaymentDetailsId());
////		}
//		List<MakePaymentEntity> paymentList = makePaymentRepo.findByHeaderId(invoiceHeaderid);
//		for (MakePaymentEntity pay : paymentList) {
//			makePaymentService.deletePayment(pay.getPaymentId());
//		}
//
//		invoiceHeaderRepo.deleteById(invoiceHeaderid);
//		return "invoice header is deleted id:" + invoiceHeaderid;
		List<StatusMaster> status = statusmasterrepo.findAllByStatusType("DELETE");

		existing.setStatus(status.get(0));
		existing.setStatusId(status.get(0).getStatusId());
		invoiceHeaderRepo.save(existing);
		return "invoice header is deleted id:" + invoiceHeaderid;
	}

//	public InvoiceHeaderEntity updateInvoiceHeader(Long invoiceHeaderid, InvoiceHeaderEntity invoiceHeader) {
//		InvoiceHeaderEntity existing = invoiceHeaderRepo.findById(invoiceHeaderid)
//				.orElseThrow(() -> new RuntimeException("Invoice not found with id: " + invoiceHeaderid));
//
//		if (!existing.getInvoiceTypeName().equals(invoiceHeader.getInvoiceTypeName())
//				|| !existing.getCustomerId().equals(invoiceHeader.getCustomerId())) {
//
//			String typePrefix = invoiceHeader.getInvoiceTypeName().substring(0, 1).toUpperCase();
//			String financialYear = getFinancialYear();
//
//			Optional<ManageCustomerEntity> cust = manageCustomerRepo.findById(invoiceHeader.getCustomerId());
//
//			if (cust.isPresent()) {
//				String customerCode = cust.get().getCustomerCode();
//				if (customerCode == null || customerCode.isEmpty()) {
//					customerCode = "abcd";
//				}
//				String prefix = typePrefix + financialYear + customerCode;
//
//				InvoiceHeaderEntity lastInvoice = invoiceHeaderRepo
//						.findTopByTypeOfInvoiceHeaderAndInvoiceNoStartingWithOrderByInvoiceNoDesc("SALES", prefix);
//
//				int nextNumber = 1;
//				if (lastInvoice != null) {
//					String lastNo = lastInvoice.getInvoiceNo().substring(prefix.length());
//					try {
//						nextNumber = Integer.parseInt(lastNo) + 1;
//					} catch (Exception e) {
//						nextNumber = 1;
//					}
//				}
//
//				String runningNo = String.format("%03d", nextNumber);
//				String newInvoiceNo = prefix + runningNo;
//				existing.setInvoiceNo(newInvoiceNo);
//			}
//		}
//
//		existing.setSupplierId(invoiceHeader.getSupplierId());
//		existing.setInvoiceDate(invoiceHeader.getInvoiceDate());
//		existing.setPoNo(invoiceHeader.getPoNo());
//		existing.setPoDate(invoiceHeader.getPoDate());
//		existing.setTermOfDelivery(invoiceHeader.getTermOfDelivery());
//		existing.setTypeOfInvoiceHeader(invoiceHeader.getTypeOfInvoiceHeader());
//		existing.setInvoiceTypeName(invoiceHeader.getInvoiceTypeName());
//
//		String type = invoiceHeader.getTypeOfInvoiceHeader();
//
//		if (type != null) {
//			if (type.equalsIgnoreCase("SALES")) {
//				existing.setSupplier(null);
//				existing.setSupplierId(null);
//				existing.setCustomerId(invoiceHeader.getCustomerId());
//
//			} else if (type.equalsIgnoreCase("PURCHASE")) {
//				existing.setCustomer(null);
//				existing.setCustomerId(null);
//				existing.setSupplierId(invoiceHeader.getSupplierId());
//			}
//		}
//
//		InvoiceHeaderEntity saved = invoiceHeaderRepo.save(existing);
//
//		PaymentDetailsEntity payment = paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(invoiceHeaderid);
//
//		if (payment != null) {
//			paymentDetailsService.calculateSummary(invoiceHeaderid);
//		}
//		return saved;
//	}
	public InvoiceHeaderEntity updateInvoiceHeader(Long invoiceHeaderid, InvoiceHeaderEntity invoiceHeader) {
		InvoiceHeaderEntity existing = invoiceHeaderRepo.findById(invoiceHeaderid)
				.orElseThrow(() -> new RuntimeException("Invoice not found with id: " + invoiceHeaderid));

		String type = invoiceHeader.getTypeOfInvoiceHeader();

		if ("SALES".equalsIgnoreCase(type)) {
			if (!existing.getInvoiceTypeName().equals(invoiceHeader.getInvoiceTypeName())
					|| !existing.getCustomerId().equals(invoiceHeader.getCustomerId())) {

				String typePrefix = invoiceHeader.getInvoiceTypeName().substring(0, 1).toUpperCase();
				String financialYear = getFinancialYear();
				Optional<ManageCustomerEntity> cust = manageCustomerRepo.findById(invoiceHeader.getCustomerId());

				if (cust.isPresent()) {
					String customerCode = cust.get().getCustomerCode();
					customerCode = (customerCode == null || customerCode.isEmpty()) ? "ABCD" : customerCode;
					String customerPart = customerCode.length() >= 3 ? customerCode.substring(0, 3).toUpperCase()
							: customerCode.toUpperCase();
					String prefix = typePrefix + financialYear + customerPart;
					String oldInvoiceNo = existing.getInvoiceNo();
					String lastThreeDigits = "001";
					if (oldInvoiceNo != null && oldInvoiceNo.length() >= 3) {
						lastThreeDigits = oldInvoiceNo.substring(oldInvoiceNo.length() - 3);
					}

//					InvoiceHeaderEntity lastInvoice = invoiceHeaderRepo
//							.findTopByTypeOfInvoiceHeaderAndInvoiceNoStartingWithOrderByInvoiceNoDesc("SALES", prefix);

//					int nextNumber = 1;
//					if (lastInvoice != null) {
//						try {
//							String lastNo = lastInvoice.getInvoiceNo().substring(prefix.length());
//							nextNumber = Integer.parseInt(lastNo) + 1;
//						} catch (Exception e) {
//							nextNumber = 1;
//						}
//					}
					String invNo = prefix + lastThreeDigits;
					if (!invoiceHeaderRepo.existsByInvoiceNo(invNo)) {
						existing.setInvoiceNo(prefix + lastThreeDigits);
					} else {
						throw new RuntimeException("Invoice Number '" + invNo + "' is already exists.");
					}

				}
			}
			existing.setCustomerId(invoiceHeader.getCustomerId());
			existing.setInvoiceTypeName(invoiceHeader.getInvoiceTypeName());
			existing.setSupplierId(null);
		} else if ("PURCHASE".equalsIgnoreCase(type)) {
			existing.setSupplierId(invoiceHeader.getSupplierId());
			existing.setInvoiceNo(invoiceHeader.getInvoiceNo());
			existing.setCustomerId(null);
			existing.setInvoiceTypeName(null);
		}

		existing.setInvoiceDate(invoiceHeader.getInvoiceDate());
		existing.setPoNo(invoiceHeader.getPoNo());
		existing.setPoDate(invoiceHeader.getPoDate());
		existing.setTermOfDelivery(invoiceHeader.getTermOfDelivery());
		existing.setTypeOfInvoiceHeader(type);

		InvoiceHeaderEntity saved = invoiceHeaderRepo.save(existing);

		Optional<PaymentDetailsEntity> payment = paymentDetailsRepo
				.findByInvoiceHeader_InvoiceHeaderId(invoiceHeaderid);
		if (payment != null) {
			paymentDetailsService.calculateSummary(invoiceHeaderid);
		}

		return saved;
	}

	public byte[] genretaepdf(Long invoiceHeaderId) throws Exception {

		InvoiceHeaderEntity header = invoiceHeaderRepo.findById(invoiceHeaderId)
				.orElseThrow(() -> new RuntimeException("Invoice not found"));

		String gstNo = header.getCustomer().getGstNo();
		String panNo = header.getCustomer().getPanNo();
		String companyName = header.getCustomer().getCustomerName();

		String stateName = "";
		if (header.getCustomer() != null && header.getCustomer().getState() != null) {
			stateName = header.getCustomer().getState().getStateName();
		}
		boolean isSameState = "tamilnadu".equalsIgnoreCase(stateName) || "tn".equalsIgnoreCase(stateName);

		double commonTaxRate = 0.0;
		if (header.getInvoiceDetails() != null && !header.getInvoiceDetails().isEmpty()) {
			Double firstItemTax = header.getInvoiceDetails().get(0).getTax();
			commonTaxRate = (firstItemTax != null) ? firstItemTax : 0.0;
		}

		PaymentDetailsEntity payment = paymentDetailsService.calculateSummary(invoiceHeaderId);

		InputStream reportStream = getClass().getResourceAsStream("/static/Invoice.jrxml");
		InputStream logoStream = getClass().getResourceAsStream("/static/rytways.png");
		InputStream stampStream = getClass().getResourceAsStream("/static/stamp.png");
		InputStream stampWithSign = getClass().getResourceAsStream("/static/stampWithSign.png");
		JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

		Map<String, Object> parameters = new HashMap<>();
		parameters.put("logoImage", logoStream);

		parameters.put("stampImage", stampStream);
		parameters.put("stampWithSign", stampWithSign);

		parameters.put("invoiceNo", header.getInvoiceNo());
//	        parameters.put("date", header.getInvoiceDate());
		parameters.put("deliveryAddress", "test");
		parameters.put("invoiceDate", header.getInvoiceDate());

		parameters.put("poDate", header.getPoDate());

		parameters.put("orderNo", header.getPoNo() != null ? String.valueOf(header.getPoNo()) : "");

		if (header.getCustomer() != null) {
			parameters.put("customerName", header.getCustomer().getCustomerName());
			parameters.put("customerAddress",
					header.getCustomer().getAddress() + ", " + header.getCustomer().getCity());
			parameters.put("customerPhoneNo", header.getCustomer().getContactNo());
			parameters.put("customerEmailId", header.getCustomer().getEmail());
			parameters.put("customerGstinNo", header.getCustomer().getGstNo());

			parameters.put("customerStateName", stateName);
		}
		Optional<CompanyMaster> companyOpt = companyMasterRepo.findById(1L);
		CompanyMaster company = companyOpt.get();
		if (company != null) {

			parameters.put("companyStateName", company.getState().getStateName());
			parameters.put("companyName", company.getCompanyName());
			parameters.put("companyAddress", company.getCompanyAddress());
			parameters.put("companyEmailId", company.getEmailId());
			parameters.put("companyPhoneNo", company.getPhoneNo());
			parameters.put("companyGstNo", company.getGstNo());
			parameters.put("companyPanNo", company.getPanNo());

		}

		if (payment != null) {

			if (isSameState) {

				parameters.put("cgst", (commonTaxRate / 2) + " %");
				parameters.put("sgst", (commonTaxRate / 2) + " %");
				parameters.put("igst", " 0%");
			} else {
				parameters.put("cgst", "0 %");
				parameters.put("sgst", "0 %");
				parameters.put("igst", commonTaxRate + " %");
			}

			parameters.put("sGstAmount", payment.getSgst());
			parameters.put("cGstAmount", payment.getCgst());
			parameters.put("iGstAmount", payment.getIgst());
			parameters.put("totalGrossAmount", payment.getGrossAmount());
			parameters.put("netTotal", payment.getNetTotal());
			parameters.put("totalGst", payment.getTotalGst());
			parameters.put("advance", payment.getAdvance());
			parameters.put("balanceAmount", payment.getBalanceAmount());
			parameters.put("amountInWords",
					"Rs. " + numberToWords.convertToWords(payment.getNetTotal().longValue()) + " Only");
		}

		List<CompanyBankAccountsEntity> bankAccounts = companyBankAccountsRepo.findAll();

		if (!bankAccounts.isEmpty()) {

			CompanyBankAccountsEntity bankDetails = bankAccounts.get(0);
			System.out.println("DEBUG: Bank Name: " + bankDetails.getBankName());
			System.out.println("check all bank details" + bankDetails.getBankName() + bankDetails.getAccountNo()
					+ bankDetails.getIfscCode());
			parameters.put("companyBankName", bankDetails.getBankName() != null ? bankDetails.getBankName() : " ");
			parameters.put("companyAccountNo", bankDetails.getAccountNo() != null ? bankDetails.getAccountNo() : " ");
//			parameters.put("companyGstNo", bankDetails.getCompany().getGstNo());
//			parameters.put("companyPanNo", bankDetails.getCompany().getPanNo());
			parameters.put("companyIfscCode", bankDetails.getIfscCode() != null ? bankDetails.getIfscCode() : " ");
//			parameters.put("companyName", header.getCustomer().getCustomerName());

		} else {
			System.out.println("bank account is empty");
		}

		List<Map<String, Object>> tableData = header.getInvoiceDetails().stream().map(detail -> {
			Map<String, Object> map = new HashMap<>();
			map.put("sacCode", detail.getSacCode().getSacCode());
			map.put("description", detail.getItemDescription());
			map.put("amount", detail.getAmount());
			return map;
		}).collect(Collectors.toList());
		int totalRequiredRows = 7;
		int currentDataSize = tableData.size();
		if (currentDataSize < totalRequiredRows) {
			for (int i = 0; i < (totalRequiredRows - currentDataSize); i++) {
				Map<String, Object> emptyRow = new HashMap<>();
				emptyRow.put("sacCode", "");
				emptyRow.put("description", "");
				emptyRow.put("amount", null);
				tableData.add(emptyRow);
			}
		}

		JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(tableData);
//table contensts
		parameters.put("tableData", dataSource);
		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters,
				new net.sf.jasperreports.engine.JREmptyDataSource());

		return JasperExportManager.exportReportToPdf(jasperPrint);

	}

	public byte[] generatePurchaseOrderPdf(Long invoiceHeaderId) throws Exception {

		InvoiceHeaderEntity header = invoiceHeaderRepo.findById(invoiceHeaderId)
				.orElseThrow(() -> new RuntimeException("Purchase Order not found"));

		String stateName = "";
		if (header.getSupplier() != null && header.getSupplier().getState() != null) {
			stateName = header.getSupplier().getState().getStateName();
		}

		boolean isSameState = "tamilnadu".equalsIgnoreCase(stateName) || "tn".equalsIgnoreCase(stateName);

		double commonTaxRate = 0.0;
		if (header.getInvoiceDetails() != null && !header.getInvoiceDetails().isEmpty()) {
			Double firstItemTax = header.getInvoiceDetails().get(0).getTax();
			commonTaxRate = (firstItemTax != null) ? firstItemTax : 0.0;
		}

		PaymentDetailsEntity payment = paymentDetailsService.calculateSummary(invoiceHeaderId);

		InputStream reportStream = getClass().getResourceAsStream("/static/purchaseOrder.jrxml");
		InputStream logoStream = getClass().getResourceAsStream("/static/rytways.png");
		InputStream stampWithSign = getClass().getResourceAsStream("/static/stampWithSign.png");

		JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

		Map<String, Object> parameters = new HashMap<>();
		parameters.put("logoImage", logoStream);
		parameters.put("stampWithSign", stampWithSign);

		parameters.put("poNo", header.getPoNo() != null ? String.valueOf(header.getPoNo()) : header.getInvoiceNo());
		parameters.put("poDate", header.getPoDate());
		parameters.put("invoiceNo", header.getInvoiceNo());
		parameters.put("invoiceDate", header.getInvoiceDate());

		if (header.getSupplier() != null) {
//			parameters.put("customerName", header.getCustomer().getCustomerName());
			parameters.put("supplierName", header.getSupplier().getSupplierName());
			parameters.put("supplierAddress", header.getSupplier().getAddress());
			parameters.put("address", header.getSupplier().getAddress() + ", " + header.getSupplier().getCity());
			parameters.put("phoneNo", header.getSupplier().getContactNo());
			parameters.put("officialEmailId", header.getSupplier().getEmail());
			parameters.put("gstinNo", header.getSupplier().getGstNo());
			parameters.put("panNo", header.getSupplier().getPanNo());
			parameters.put("stateName", stateName);
			parameters.put("contactPerson",
					header.getSupplier().getContactPerson() != null ? header.getSupplier().getContactPerson() : "");
		}

		parameters.put("deliveryAddress",
				header.getTermOfDelivery() != null ? header.getTermOfDelivery() : "test addrs");

		if (payment != null) {
			if (isSameState) {
				parameters.put("cgst", (commonTaxRate / 2) + " %");
				parameters.put("sgst", (commonTaxRate / 2) + " %");
				parameters.put("igst", "0 %");
			} else {
				parameters.put("cgst", "0 %");
				parameters.put("sgst", "0 %");
				parameters.put("igst", commonTaxRate + " %");
			}

			parameters.put("sGstAmount", payment.getSgst());
			parameters.put("cGstAmount", payment.getCgst());
			parameters.put("iGstAmount", payment.getIgst());
			parameters.put("totalGst", payment.getTotalGst());
			parameters.put("netTotal", payment.getNetTotal());
			parameters.put("balanceAmount", payment.getBalanceAmount());
			parameters.put("amountInWords",
					"Rs. " + numberToWords.convertToWords(payment.getNetTotal().longValue()) + " Only");
		}

		List<Map<String, Object>> tableData = header.getInvoiceDetails().stream().map(detail -> {
			Long sNo = 1L;
			Map<String, Object> map = new HashMap<>();
			map.put("description", detail.getItemDescription());
			map.put("amount", detail.getNetTotal());

			map.put("sNo", sNo);
			sNo++;
			return map;
		}).collect(Collectors.toList());

		int totalRequiredRows = 8;
		int currentSize = tableData.size();
		if (currentSize < totalRequiredRows) {
			for (int i = 0; i < (totalRequiredRows - currentSize); i++) {
				Map<String, Object> emptyRow = new HashMap<>();
				emptyRow.put("description", "");
				emptyRow.put("amount", null);
				emptyRow.put("sNo", null);
				tableData.add(emptyRow);
			}
		}

		JRBeanCollectionDataSource tableDataSource = new JRBeanCollectionDataSource(tableData);
		parameters.put("tableData", tableDataSource);

		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters,
				new net.sf.jasperreports.engine.JREmptyDataSource());

		return JasperExportManager.exportReportToPdf(jasperPrint);
	}

	public ByteArrayInputStream generateExcel() throws IOException {

		List<InvoiceHeaderEntity> salesList = invoiceHeaderRepo.findByTypeOfInvoiceHeader("SALES");

		try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

			Sheet sheet = workbook.createSheet("INVOICE BILL");
			sheet.setColumnWidth(0, 5 * 256); // S.No
			sheet.setColumnWidth(1, 15 * 256); // Invoice Date
			sheet.setColumnWidth(2, 20 * 256); // Invoice No
			sheet.setColumnWidth(3, 40 * 256); // Customer Name
			sheet.setColumnWidth(4, 20 * 256); // GST No
			sheet.setColumnWidth(5, 12 * 256); // Gross
			sheet.setColumnWidth(6, 12 * 256); // CGST
			sheet.setColumnWidth(7, 12 * 256); // SGST
			sheet.setColumnWidth(8, 12 * 256); // IGST
			sheet.setColumnWidth(9, 15 * 256); // Total GST
			sheet.setColumnWidth(10, 15 * 256); // Net Total
			sheet.setColumnWidth(11, 15 * 256); // Margin Amt
			sheet.setColumnWidth(12, 15 * 256); // Buying Price
			sheet.setColumnWidth(13, 15 * 256); // Received Amt
			sheet.setColumnWidth(14, 15 * 256); // Balance Amt
			String[] columns = { "S.No", "Invoice Date", "Invoice No.", "Customer Name", "GST No", "Gross", "CGST",
					"SGST", "IGST", "Total GST", "Net Total", "Margin Amt", "Buying Price", "Received Amt",
					"Balance Amt" };

			Row headerRow = sheet.createRow(0);
			for (int i = 0; i < columns.length; i++) {
				headerRow.createCell(i).setCellValue(columns[i]);
			}

			int rowIdx = 1;
			int sNo = 1;

			double totalCGST = 0, totalSGST = 0, totalIGST = 0;
			double totalGross = 0;
			double totalMargin = 0;
			double totalBuying = 0;
			double totalBalance = 0;
			double totalNetTotal = 0;
			double totalRecieved = 0;

			BigDecimal margin = BigDecimal.ZERO;
			BigDecimal buying = BigDecimal.ZERO;
			BigDecimal balance = BigDecimal.ZERO;
			BigDecimal netTotal = BigDecimal.ZERO;
			BigDecimal received = BigDecimal.ZERO;

			for (InvoiceHeaderEntity invoice : salesList) {
				if (invoice.getStatus() != null && "Cancel".equalsIgnoreCase(invoice.getStatus().getStatusName())) {
					continue;
				}

				Row row = sheet.createRow(rowIdx++);
				row.createCell(0).setCellValue(sNo++);
				row.createCell(1)
						.setCellValue(invoice.getInvoiceDate() != null ? invoice.getInvoiceDate().toString() : "");
				row.createCell(2).setCellValue(invoice.getInvoiceNo());
				row.createCell(3)
						.setCellValue(invoice.getCustomer() != null ? invoice.getCustomer().getCustomerName() : "");
				row.createCell(4).setCellValue(invoice.getCustomer() != null ? invoice.getCustomer().getGstNo() : "");

				double gross = 0, gst = 0;

//				double totalGross = 0;

				Optional<PaymentDetailsEntity> paymentOptions = paymentDetailsRepo
						.findByInvoiceHeader_InvoiceHeaderId(invoice.getInvoiceHeaderId());

				PaymentDetailsEntity paymentOpt = paymentOptions.orElse(null);
				if (paymentOpt != null) {
					gross = paymentOpt.getGrossAmount() != null ? paymentOpt.getGrossAmount().doubleValue() : 0;
					gst = paymentOpt.getTotalGst() != null ? paymentOpt.getTotalGst().doubleValue() : 0;
					margin = paymentOpt.getTotalMarginAmount() != null ? paymentOpt.getTotalMarginAmount()
							: BigDecimal.ZERO;
					buying = paymentOpt.getTotalBuyingPrice() != null ? paymentOpt.getTotalBuyingPrice()
							: BigDecimal.ZERO;
					balance = paymentOpt.getBalanceAmount() != null ? paymentOpt.getBalanceAmount() : BigDecimal.ZERO;
					netTotal = paymentOpt.getNetTotal() != null ? paymentOpt.getNetTotal() : BigDecimal.ZERO;
					received = paymentOpt.getUtilizedAmount() != null ? paymentOpt.getUtilizedAmount()
							: BigDecimal.ZERO;

				} else {
					gross = 0;
					gst = 0;
				}

				double cgst = gst / 2;
				double sgst = gst / 2;
				double igst = 0;

				row.createCell(5).setCellValue(gross);
				row.createCell(6).setCellValue(cgst);
				row.createCell(7).setCellValue(sgst);
				row.createCell(8).setCellValue(igst);
				row.createCell(9).setCellValue(gst);
				row.createCell(10).setCellValue(netTotal.doubleValue());
				row.createCell(11).setCellValue(margin.doubleValue());
				row.createCell(12).setCellValue(buying.doubleValue());
				row.createCell(13).setCellValue(received.doubleValue());
				row.createCell(14).setCellValue(balance.doubleValue());

				totalGross += gross;
				totalCGST += cgst;
				totalSGST += sgst;
				totalIGST += igst;
				totalMargin += margin.doubleValue();
				totalBuying += buying.doubleValue();
				totalBalance += balance.doubleValue();
				totalNetTotal += netTotal.doubleValue();
				totalRecieved += received.doubleValue();
			}

			Row totalRow = sheet.createRow(rowIdx + 1);
			totalRow.createCell(4).setCellValue("Total");
			totalRow.createCell(5).setCellValue(totalGross);
			totalRow.createCell(6).setCellValue(totalCGST);
			totalRow.createCell(7).setCellValue(totalSGST);
			totalRow.createCell(8).setCellValue(totalIGST);
			totalRow.createCell(9).setCellValue(totalCGST + totalSGST + totalIGST);
			totalRow.createCell(10).setCellValue(totalNetTotal);
			totalRow.createCell(11).setCellValue(totalMargin);
			totalRow.createCell(12).setCellValue(totalBuying);
			totalRow.createCell(13).setCellValue(totalRecieved);
			totalRow.createCell(14).setCellValue(totalBalance);

			workbook.write(out);
			return new ByteArrayInputStream(out.toByteArray());
		}

	}

	public ByteArrayInputStream generatePurchaseExcel() throws IOException {

		List<InvoiceHeaderEntity> purchaseList = invoiceHeaderRepo.findByTypeOfInvoiceHeader("PURCHASE");

		try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

			Sheet sheet = workbook.createSheet("PURCHASE BILL");
			sheet.setColumnWidth(0, 5 * 256); // S.No
			sheet.setColumnWidth(1, 15 * 256); // Invoice Date
			sheet.setColumnWidth(2, 20 * 256); // Invoice No
			sheet.setColumnWidth(3, 40 * 256); // Customer Name
			sheet.setColumnWidth(4, 20 * 256); // GST No
			sheet.setColumnWidth(5, 12 * 256); // Gross
			sheet.setColumnWidth(6, 12 * 256); // CGST
			sheet.setColumnWidth(7, 12 * 256); // SGST
			sheet.setColumnWidth(8, 12 * 256); // IGST
			sheet.setColumnWidth(9, 15 * 256); // Total GST
			sheet.setColumnWidth(10, 15 * 256); // Net Total

			sheet.setColumnWidth(11, 15 * 256); // Received Amt
			sheet.setColumnWidth(12, 15 * 256); // Balance Amt

			String[] columns = { "S.No", "Invoice Date", "Invoice No.", "Supplier Name", "GST No", "Gross", "CGST",
					"SGST", "IGST", "Total GST", "Net Total", "Received Amt", "Balance Amt" };

			Row headerRow = sheet.createRow(0);
			for (int i = 0; i < columns.length; i++) {
				headerRow.createCell(i).setCellValue(columns[i]);
			}

			int rowIdx = 1;
			int sNo = 1;

			double totalGross = 0;
			double totalCGST = 0, totalSGST = 0, totalIGST = 0;

			double totalBalance = 0;
			double totalNetTotal = 0;
			double totalRecieved = 0;
			BigDecimal balance = BigDecimal.ZERO;
			BigDecimal netTotal = BigDecimal.ZERO;
			BigDecimal received = BigDecimal.ZERO;

			for (InvoiceHeaderEntity invoice : purchaseList) {

				Row row = sheet.createRow(rowIdx++);
				row.createCell(0).setCellValue(sNo++);
				row.createCell(1)
						.setCellValue(invoice.getInvoiceDate() != null ? invoice.getInvoiceDate().toString() : "");
				row.createCell(2).setCellValue(invoice.getInvoiceNo());

				String supplierName = invoice.getSupplier() != null ? invoice.getSupplier().getSupplierName() : "";
				String supplierGst = invoice.getSupplier() != null ? invoice.getSupplier().getGstNo() : "";

				row.createCell(3).setCellValue(supplierName);
				row.createCell(4).setCellValue(supplierGst);

				double gross = 0, gst = 0;

//				Optional<PaymentDetailsEntity> paymentOpt = paymentDetailsRepo
//						.findByInvoiceHeaderId(invoice.getInvoiceHeaderId());
//
//				if (paymentOpt.isPresent()) {
//					PaymentDetailsEntity p = paymentOpt.get();
//					gross = p.getGrossAmount() != null ? p.getGrossAmount().doubleValue() : 0;
//					gst = p.getTotalGst() != null ? p.getTotalGst().doubleValue() : 0;
//				}

				Optional<PaymentDetailsEntity> paymentOptional = paymentDetailsRepo
						.findByInvoiceHeader_InvoiceHeaderId(invoice.getInvoiceHeaderId());
				PaymentDetailsEntity paymentOpt = paymentOptional.get();
				gross = paymentOpt.getGrossAmount() != null ? paymentOpt.getGrossAmount().doubleValue() : 0;
				gst = paymentOpt.getTotalGst() != null ? paymentOpt.getTotalGst().doubleValue() : 0;
				balance = paymentOpt.getBalanceAmount() != null ? paymentOpt.getBalanceAmount() : BigDecimal.ZERO;
				netTotal = paymentOpt.getNetTotal() != null ? paymentOpt.getNetTotal() : BigDecimal.ZERO;
				received = paymentOpt.getUtilizedAmount() != null ? paymentOpt.getUtilizedAmount() : BigDecimal.ZERO;

				double cgst = gst / 2;
				double sgst = gst / 2;
				double igst = 0;

				row.createCell(5).setCellValue(gross);
				row.createCell(6).setCellValue(cgst);
				row.createCell(7).setCellValue(sgst);
				row.createCell(8).setCellValue(igst);
				row.createCell(9).setCellValue(gst);
				row.createCell(10).setCellValue(netTotal.doubleValue());
				row.createCell(11).setCellValue(received.doubleValue());
				row.createCell(12).setCellValue(balance.doubleValue());

				totalGross += gross;
				totalCGST += cgst;
				totalSGST += sgst;
				totalIGST += igst;
				totalBalance += balance.doubleValue();
				totalNetTotal += netTotal.doubleValue();
				totalRecieved += received.doubleValue();
			}

			Row totalRow = sheet.createRow(rowIdx + 1);
			totalRow.createCell(4).setCellValue("Total");
			totalRow.createCell(5).setCellValue(totalGross);
			totalRow.createCell(6).setCellValue(totalCGST);
			totalRow.createCell(7).setCellValue(totalSGST);
			totalRow.createCell(8).setCellValue(totalIGST);
			totalRow.createCell(9).setCellValue(totalCGST + totalSGST + totalIGST);
			totalRow.createCell(10).setCellValue(totalNetTotal);

			totalRow.createCell(11).setCellValue(totalRecieved);
			totalRow.createCell(12).setCellValue(totalBalance);

			workbook.write(out);
			return new ByteArrayInputStream(out.toByteArray());
		}
	}

	public List<PaymentDetailsEntity> getGstReportSummaryFiltered(LocalDate fromDate, LocalDate toDate) {
		LocalDate finalFromDate = fromDate;
		LocalDate finalToDate = toDate;

		if (finalFromDate == null && finalToDate == null) {
			LocalDate today = LocalDate.now();
			finalFromDate = today.withDayOfMonth(1);
			finalToDate = today.withDayOfMonth(today.lengthOfMonth());
		}

		PaymentDetailsEntity totalSales = calculateGstTotalFiltered("SALES", "Total Sales", finalFromDate, finalToDate);
		PaymentDetailsEntity totalPurchase = calculateGstTotalFiltered("PURCHASE", "Total Purchase", finalFromDate,
				finalToDate);

		PaymentDetailsEntity netGst = new PaymentDetailsEntity();
		netGst.setTypeofPaymentDetails("Net GST");
		netGst.setCgst(totalSales.getCgst().subtract(totalPurchase.getCgst()));
		netGst.setSgst(totalSales.getSgst().subtract(totalPurchase.getSgst()));
		netGst.setIgst(totalSales.getIgst().subtract(totalPurchase.getIgst()));
		netGst.setTotalGst(netGst.getCgst().add(netGst.getSgst()).add(netGst.getIgst()));

		List<PaymentDetailsEntity> result = new ArrayList<>();
		result.add(totalSales);
		result.add(totalPurchase);
		result.add(netGst);

		return result;
	}

	private PaymentDetailsEntity calculateGstTotalFiltered(String type, String label, LocalDate fromDate,
			LocalDate toDate) {
		Specification<InvoiceHeaderEntity> spec = Specification.where(InvoiceHeaderSpec.invoiceTypeOfHeaderLike(type))
				.and(InvoiceHeaderSpec.invoiceDateFrom(fromDate)).and(InvoiceHeaderSpec.invoiceDateTo(toDate));

		if ("SALES".equalsIgnoreCase(type)) {
			spec = spec.and(InvoiceHeaderSpec.excludeCanceledInvoices());
		}

		List<InvoiceHeaderEntity> headerList = invoiceHeaderRepo.findAll(spec);

		BigDecimal cgst = BigDecimal.ZERO;
		BigDecimal sgst = BigDecimal.ZERO;
		BigDecimal igst = BigDecimal.ZERO;

		for (InvoiceHeaderEntity header : headerList) {
			PaymentDetailsEntity p = header.getPaymentDetails();
			if (p != null) {
				if (p.getCgst() != null)
					cgst = cgst.add(p.getCgst());
				if (p.getSgst() != null)
					sgst = sgst.add(p.getSgst());
				if (p.getIgst() != null)
					igst = igst.add(p.getIgst());
			}
		}

		PaymentDetailsEntity summary = new PaymentDetailsEntity();
		summary.setTypeofPaymentDetails(label);
		summary.setCgst(cgst);
		summary.setSgst(sgst);
		summary.setIgst(igst);
		summary.setTotalGst(cgst.add(sgst).add(igst));

		return summary;
	}

//	public List<PaymentDetailsEntity> getGstReportSummary() {
//
//		PaymentDetailsEntity totalSales = calculateGstTotal("SALES", "Total Sales");
//
//		PaymentDetailsEntity totalPurchase = calculateGstTotal("PURCHASE", "Total Purchase");
//
//		PaymentDetailsEntity netGst = new PaymentDetailsEntity();
//		netGst.setTypeofPaymentDetails("Net GST");
//
//		netGst.setCgst(totalSales.getCgst().subtract(totalPurchase.getCgst()));
//		netGst.setSgst(totalSales.getSgst().subtract(totalPurchase.getSgst()));
//		netGst.setIgst(totalSales.getIgst().subtract(totalPurchase.getIgst()));
//
//		netGst.setTotalGst(netGst.getCgst().add(netGst.getSgst()).add(netGst.getIgst()));
//
//		List<PaymentDetailsEntity> result = new ArrayList<>();
//		result.add(totalSales);
//		result.add(totalPurchase);
//		result.add(netGst);
//
//		return result;
//	}
//
//	private PaymentDetailsEntity calculateGstTotal(String type, String label) {
//
//		List<PaymentDetailsEntity> list = paymentDetailsRepo.findByTypeofPaymentDetails(type);
//
//		BigDecimal cgst = BigDecimal.ZERO;
//		BigDecimal sgst = BigDecimal.ZERO;
//		BigDecimal igst = BigDecimal.ZERO;
//
//		for (PaymentDetailsEntity p : list) {
//			if (p.getCgst() != null)
//				cgst = cgst.add(p.getCgst());
//			if (p.getSgst() != null)
//				sgst = sgst.add(p.getSgst());
//			if (p.getIgst() != null)
//				igst = igst.add(p.getIgst());
//		}
//
//		PaymentDetailsEntity summary = new PaymentDetailsEntity();
//		summary.setTypeofPaymentDetails(label);
//		summary.setCgst(cgst);
//		summary.setSgst(sgst);
//		summary.setIgst(igst);
//		summary.setTotalGst(cgst.add(sgst).add(igst));
//
//		return summary;
//	}

	public ByteArrayInputStream generateCombinedGstExcel(LocalDate fromDate, LocalDate toDate) throws IOException {
//
//		List<InvoiceHeaderEntity> salesList = invoiceHeaderRepo.findByTypeOfInvoiceHeader("SALES");
//		List<InvoiceHeaderEntity> purchaseList = invoiceHeaderRepo.findByTypeOfInvoiceHeader("PURCHASE");

		List<InvoiceHeaderEntity> salesList = invoiceHeaderRepo.findByTypeOfInvoiceHeaderAndDateRange("SALES", fromDate,
				toDate);
		List<InvoiceHeaderEntity> purchaseList = invoiceHeaderRepo.findByTypeOfInvoiceHeaderAndDateRange("PURCHASE",
				fromDate, toDate);
		try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

			Sheet sheet = workbook.createSheet("GST REPORT");
			int rowIdx = 0;

			sheet.createRow(rowIdx++).createCell(0).setCellValue("INVOICE BILL");

			String[] columns = { "S.No", "Invoice Date", "Invoice No.", "Customer Name", "GST No", "Gross", "CGST",
					"SGST", "IGST", "Total GST" };

			Row headerRow = sheet.createRow(rowIdx++);
			for (int i = 0; i < columns.length; i++) {
				headerRow.createCell(i).setCellValue(columns[i]);
			}

			int sNo = 1;
			double salesGross = 0, salesCGST = 0, salesSGST = 0, salesIGST = 0, salesTotalGST = 0;

			for (InvoiceHeaderEntity invoice : salesList) {
				Row row = sheet.createRow(rowIdx++);
				row.createCell(0).setCellValue(sNo++);
				row.createCell(1)
						.setCellValue(invoice.getInvoiceDate() != null ? invoice.getInvoiceDate().toString() : "");
				row.createCell(2).setCellValue(invoice.getInvoiceNo());
				row.createCell(3)
						.setCellValue(invoice.getCustomer() != null ? invoice.getCustomer().getCustomerName() : "");
				row.createCell(4).setCellValue(invoice.getCustomer() != null ? invoice.getCustomer().getGstNo() : "");

				double gross = 0, gst = 0;
//				Optional<PaymentDetailsEntity> paymentOpt = paymentDetailsRepo
//						.findByInvoiceHeaderId(invoice.getInvoiceHeaderId());
//
//				if (paymentOpt.isPresent()) {
//					PaymentDetailsEntity p = paymentOpt.get();
//					gross = p.getGrossAmount() != null ? p.getGrossAmount().doubleValue() : 0;
//					gst = p.getTotalGst() != null ? p.getTotalGst().doubleValue() : 0;
//				}
				Optional<PaymentDetailsEntity> payment = paymentDetailsRepo
						.findByInvoiceHeader_InvoiceHeaderId(invoice.getInvoiceHeaderId());

				if (payment.isPresent()) {
					PaymentDetailsEntity paymentOpt = payment.get();
					gross = paymentOpt.getGrossAmount() != null ? paymentOpt.getGrossAmount().doubleValue() : 0;
					gst = paymentOpt.getTotalGst() != null ? paymentOpt.getTotalGst().doubleValue() : 0;

				} else {
					gross = 0;
					gst = 0;
				}

				double cgst = gst / 2;
				double sgst = gst / 2;
				double igst = 0;

				row.createCell(5).setCellValue(gross);
				row.createCell(6).setCellValue(cgst);
				row.createCell(7).setCellValue(sgst);
				row.createCell(8).setCellValue(igst);
				row.createCell(9).setCellValue(gst);

				salesGross += gross;
				salesCGST += cgst;
				salesSGST += sgst;
				salesIGST += igst;
				salesTotalGST += gst;
			}

			Row salesTotalRow = sheet.createRow(rowIdx++);
			salesTotalRow.createCell(4).setCellValue("Total");
			salesTotalRow.createCell(5).setCellValue(salesGross);
			salesTotalRow.createCell(6).setCellValue(salesCGST);
			salesTotalRow.createCell(7).setCellValue(salesSGST);
			salesTotalRow.createCell(8).setCellValue(salesIGST);
			salesTotalRow.createCell(9).setCellValue(salesTotalGST);

			rowIdx++;

			sheet.createRow(rowIdx++).createCell(0).setCellValue("PURCHASE ORDER");

			int pSNo = 1;
			double purGross = 0, purCGST = 0, purSGST = 0, purIGST = 0, purTotalGST = 0;

			for (InvoiceHeaderEntity invoice : purchaseList) {
				Row row = sheet.createRow(rowIdx++);
				row.createCell(0).setCellValue(pSNo++);
				row.createCell(1)
						.setCellValue(invoice.getInvoiceDate() != null ? invoice.getInvoiceDate().toString() : "");
				row.createCell(2).setCellValue(invoice.getInvoiceNo());
				row.createCell(3)
						.setCellValue(invoice.getSupplier() != null ? invoice.getSupplier().getSupplierName() : "");
				row.createCell(4).setCellValue(invoice.getSupplier() != null ? invoice.getSupplier().getGstNo() : "");

				double gross = 0, gst = 0;
//				Optional<PaymentDetailsEntity> paymentOpt = paymentDetailsRepo
//						.findByInvoiceHeaderId(invoice.getInvoiceHeaderId());
//
//				if (paymentOpt.isPresent()) {
//					PaymentDetailsEntity p = paymentOpt.get();
//					gross = p.getGrossAmount() != null ? p.getGrossAmount().doubleValue() : 0;
//					gst = p.getTotalGst() != null ? p.getTotalGst().doubleValue() : 0;
//				}

				Optional<PaymentDetailsEntity> paymentOptional = paymentDetailsRepo
						.findByInvoiceHeader_InvoiceHeaderId(invoice.getInvoiceHeaderId());
				PaymentDetailsEntity paymentOpt = paymentOptional.get();
				gross = paymentOpt.getGrossAmount() != null ? paymentOpt.getGrossAmount().doubleValue() : 0;
				gst = paymentOpt.getTotalGst() != null ? paymentOpt.getTotalGst().doubleValue() : 0;

				double cgst = gst / 2;
				double sgst = gst / 2;
				double igst = 0;

				row.createCell(5).setCellValue(gross);
				row.createCell(6).setCellValue(cgst);
				row.createCell(7).setCellValue(sgst);
				row.createCell(8).setCellValue(igst);
				row.createCell(9).setCellValue(gst);

				purGross += gross;
				purCGST += cgst;
				purSGST += sgst;
				purIGST += igst;
				purTotalGST += gst;
			}

			Row purTotalRow = sheet.createRow(rowIdx++);
			purTotalRow.createCell(4).setCellValue("Total");
			purTotalRow.createCell(5).setCellValue(purGross);
			purTotalRow.createCell(6).setCellValue(purCGST);
			purTotalRow.createCell(7).setCellValue(purSGST);
			purTotalRow.createCell(8).setCellValue(purIGST);
			purTotalRow.createCell(9).setCellValue(purTotalGST);

			rowIdx++;

			sheet.createRow(rowIdx++).createCell(0).setCellValue("GST REPORT");

			Row sumSalesRow = sheet.createRow(rowIdx++);
			sumSalesRow.createCell(3).setCellValue("Total Sales");
			sumSalesRow.createCell(5).setCellValue(salesGross);
			sumSalesRow.createCell(6).setCellValue(salesCGST);
			sumSalesRow.createCell(7).setCellValue(salesSGST);
			sumSalesRow.createCell(8).setCellValue(salesIGST);
			sumSalesRow.createCell(9).setCellValue(salesTotalGST);

			Row sumPurRow = sheet.createRow(rowIdx++);
			sumPurRow.createCell(3).setCellValue("Total Purchase");
			sumPurRow.createCell(5).setCellValue(purGross);
			sumPurRow.createCell(6).setCellValue(purCGST);
			sumPurRow.createCell(7).setCellValue(purSGST);
			sumPurRow.createCell(8).setCellValue(purIGST);
			sumPurRow.createCell(9).setCellValue(purTotalGST);

			Row sumNetRow = sheet.createRow(rowIdx++);
			sumNetRow.createCell(3).setCellValue("Net GST");
			sumNetRow.createCell(6).setCellValue(salesCGST - purCGST);
			sumNetRow.createCell(7).setCellValue(salesSGST - purSGST);
			sumNetRow.createCell(8).setCellValue(salesIGST - purIGST);
			sumNetRow.createCell(9).setCellValue(salesTotalGST - purTotalGST);

			workbook.write(out);
			return new ByteArrayInputStream(out.toByteArray());
		}
	}

	@Transactional
	public InvoiceHeaderEntity copyInvoice(Long sourceHeaderId) {

		InvoiceHeaderEntity oldHeader = invoiceHeaderRepo.findById(sourceHeaderId)
				.orElseThrow(() -> new RuntimeException("Invoice not found"));

		InvoiceHeaderEntity newHeader = new InvoiceHeaderEntity();
		newHeader.setInvoiceNo(oldHeader.getInvoiceNo() + " (copy)");
		newHeader.setStatusId(oldHeader.getStatusId());
		newHeader.setCustomerId(oldHeader.getCustomerId());
		newHeader.setInvoiceDate(oldHeader.getInvoiceDate());
		newHeader.setPoNo(oldHeader.getPoNo());
		newHeader.setPoDate(oldHeader.getPoDate());
		newHeader.setTermOfDelivery(oldHeader.getTermOfDelivery());
		newHeader.setTypeOfInvoiceHeader(oldHeader.getTypeOfInvoiceHeader());
		List<InvoiceDetailsEntity> newItems = new ArrayList<>();
		for (InvoiceDetailsEntity item : oldHeader.getInvoiceDetails()) {
			InvoiceDetailsEntity ni = new InvoiceDetailsEntity();
			ni.setItemDescription(item.getItemDescription());
			ni.setQuantity(item.getQuantity());
			ni.setAmount(item.getAmount());
			ni.setTax(item.getTax());
			ni.setSacCodeId(item.getSacCodeId());
			ni.setNetTotal(item.getNetTotal());
			ni.setTypeOfInvoiceDetails(item.getTypeOfInvoiceDetails());
			ni.setManageServiceType(item.getManageServiceType());

			ni.setInvoiceHeader(newHeader);
			newItems.add(ni);
		}
		newHeader.setInvoiceDetails(newItems);

		if (oldHeader.getPaymentDetails() != null) {
			PaymentDetailsEntity p = oldHeader.getPaymentDetails();
			PaymentDetailsEntity np = new PaymentDetailsEntity();

			np.setGrossAmount(p.getGrossAmount());
			np.setCgst(p.getCgst());
			np.setSgst(p.getSgst());
			np.setIgst(p.getIgst());
			np.setTotalGst(p.getTotalGst());
			np.setNetTotal(p.getNetTotal());
			np.setAdvance(p.getAdvance());
			np.setBalanceAmount(p.getBalanceAmount());
			np.setUtilizedAmount(p.getUtilizedAmount());
			np.setTypeofPaymentDetails(p.getTypeofPaymentDetails());

			np.setInvoiceHeader(newHeader);
			newHeader.setPaymentDetails(np);
		}

		return invoiceHeaderRepo.save(newHeader);
	}

	public BigDecimal getAllNetTotal(String type) {
//		paymentDetailsRepo.get
		return invoiceHeaderRepo.getTotalByInvoiceType(type);
	}

	public List<Map<String, Object>> getCategoryMonthWiseGrossAmount() {
		List<InvoiceHeaderEntity> invoices = invoiceHeaderRepo.findByTypeOfInvoiceHeader("SALES");
		Map<String, BigDecimal> salesPerfomance = new HashMap<>();
		for (InvoiceHeaderEntity ih : invoices) {

			if (ih.getInvoiceDate() == null || ih.getCustomer() == null
					|| ih.getCustomer().getCustomerCatagory() == null || ih.getPaymentDetails() == null
					|| ih.getPaymentDetails().getNetTotal() == null) {
				continue;
			}

			String category = ih.getCustomer().getCustomerCatagory().getCustomerCatagory();

			int year = ih.getInvoiceDate().getYear();
			int month = ih.getInvoiceDate().getMonthValue();
			BigDecimal gross = ih.getPaymentDetails().getNetTotal();

			String key = category + "|" + year + "|" + month;

			if (salesPerfomance.containsKey(key)) {
				BigDecimal oldValue = salesPerfomance.get(key);
				salesPerfomance.put(key, oldValue.add(gross));
			} else {
				salesPerfomance.put(key, gross);
			}
		}
		List<Map<String, Object>> response = new ArrayList<>();
		for (Map.Entry<String, BigDecimal> entry : salesPerfomance.entrySet()) {

			String[] parts = entry.getKey().split("\\|");

			Map<String, Object> map = new HashMap<>();
			map.put("customerCategory", parts[0]);
			map.put("year", Integer.parseInt(parts[1]));
			map.put("month", Integer.parseInt(parts[2]));
			map.put("grossAmount", entry.getValue());

			response.add(map);
		}
		return response;

	}

	public BigDecimal getNetRevenueTotal() {
		BigDecimal sales = invoiceHeaderRepo.getTotalByInvoiceType("SALES") != null
				? invoiceHeaderRepo.getTotalByInvoiceType("SALES")
				: BigDecimal.ZERO;
		BigDecimal purchase = invoiceHeaderRepo.getTotalByInvoiceType("PURCHASE") != null
				? invoiceHeaderRepo.getTotalByInvoiceType("PURCHASE")
				: BigDecimal.ZERO;
		BigDecimal expense = expenseRepo.getTotalExpenseAmount() != null ? expenseRepo.getTotalExpenseAmount()
				: BigDecimal.ZERO;
		return sales.subtract(expense.add(purchase));

	}

	public List<Map<String, BigDecimal>> getSalesAgingReport(String referenceType) {

		List<InvoiceHeaderEntity> invoices = invoiceHeaderRepo.findByTypeOfInvoiceHeader(referenceType);

		BigDecimal d0_30 = BigDecimal.ZERO;
		BigDecimal d31_60 = BigDecimal.ZERO;
		BigDecimal d61_90 = BigDecimal.ZERO;
		BigDecimal d91_120 = BigDecimal.ZERO;
		BigDecimal d120Above = BigDecimal.ZERO;

		LocalDate today = LocalDate.now();
		for (InvoiceHeaderEntity header : invoices) {
			if (header.getInvoiceDate() == null || header.getPaymentDetails() == null
					|| header.getPaymentDetails().getBalanceAmount() == null) {
				continue;
			}

			BigDecimal balance = header.getPaymentDetails().getBalanceAmount();

			if (balance == null || balance.compareTo(BigDecimal.ZERO) <= 0) {
				continue;
			}

			LocalDate invoiceDate = header.getInvoiceDate();

			long days = today.toEpochDay() - invoiceDate.toEpochDay();

			if (days <= 30) {
				d0_30 = d0_30.add(balance);
			} else if (days <= 60) {
				d31_60 = d31_60.add(balance);
			} else if (days <= 90) {
				d61_90 = d61_90.add(balance);
			} else if (days <= 120) {
				d91_120 = d91_120.add(balance);
			} else {
				d120Above = d120Above.add(balance);
			}
		}
		List<Map<String, BigDecimal>> result = new ArrayList<>();
		Map<String, BigDecimal> agingMap = new HashMap<>();

		agingMap.put("0-30", d0_30);
		agingMap.put("31-60", d31_60);
		agingMap.put("61-90", d61_90);
		agingMap.put("91-120", d91_120);
		agingMap.put("120+", d120Above);

		result.add(agingMap);

		return result;

	}

}
