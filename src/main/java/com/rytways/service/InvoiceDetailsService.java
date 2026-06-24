package com.rytways.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.InvoiceDetailsEntity;
import com.rytways.model.InvoiceHeaderEntity;
import com.rytways.repository.InvoiceDetailsRepo;
import com.rytways.repository.InvoiceHeaderRepo;

@Service
@Transactional
public class InvoiceDetailsService {

	@Autowired
	InvoiceDetailsRepo invoiceDetailsRepo;

	@Autowired
	InvoiceHeaderRepo invoiceHeaderRepo;
	@Autowired
	PaymentDetailsService paymentDetailsService;

	public List<InvoiceDetailsEntity> getAllInvoiceDetails() {
		return invoiceDetailsRepo.findAll();
	}

	public List<Map<String, Object>> getAllServiceTypeTotalsByYear(String type, String financialYear) {
		Map<String, BigDecimal> totalsMap = new HashMap<>();
		List<InvoiceHeaderEntity> allSales = invoiceHeaderRepo.findByTypeOfInvoiceHeader(type);

		for (InvoiceHeaderEntity sales : allSales) {
			if (financialYear != null && !financialYear.isEmpty()) {
				String invoiceNo = sales.getInvoiceNo();
				String fyFromInvoice = "";

				if (invoiceNo != null && invoiceNo.length() >= 5) {
					fyFromInvoice = invoiceNo.substring(1, 5);
				}

				String formattedFY = financialYear.replace("-", "").substring(2, 4) + financialYear.substring(7);

				if (!fyFromInvoice.equals(formattedFY)) {
					continue;
				}
			}

			List<InvoiceDetailsEntity> allInvoiceDetails = sales.getInvoiceDetails();
			for (InvoiceDetailsEntity invoiceDetails : allInvoiceDetails) {
				String serviceTypeName = invoiceDetails.getManageServiceType() != null
						? invoiceDetails.getManageServiceType().getServiceTypeName()
						: "UnknownService";

				BigDecimal currentItemTotal = invoiceDetails.getNetTotal() != null ? invoiceDetails.getNetTotal()
						: BigDecimal.ZERO;

				totalsMap.put(serviceTypeName,
						totalsMap.getOrDefault(serviceTypeName, BigDecimal.ZERO).add(currentItemTotal));
			}
		}

		List<Map<String, Object>> finalResult = new ArrayList<>();
		for (Map.Entry<String, BigDecimal> entry : totalsMap.entrySet()) {
			Map<String, Object> row = new HashMap<>();
			row.put("serviceTypeName", entry.getKey());
			row.put("totalValue", entry.getValue());
			finalResult.add(row);
		}
		return finalResult;
	}

	public List<Map<String, Object>> getAllServiceTypeTotals(String type) {
		Map<String, BigDecimal> totalsMap = new HashMap<>();
		List<InvoiceHeaderEntity> allSales = invoiceHeaderRepo.findByTypeOfInvoiceHeader(type);
		for (InvoiceHeaderEntity sales : allSales) {
			List<InvoiceDetailsEntity> allInvoiceDetails = sales.getInvoiceDetails();

			for (InvoiceDetailsEntity invoiceDetails : allInvoiceDetails) {
				String serviceTypeName = invoiceDetails.getManageServiceType() != null
						? invoiceDetails.getManageServiceType().getServiceTypeName()
						: "unKonownService";
				BigDecimal currentItemTotal = invoiceDetails.getNetTotal() != null ? invoiceDetails.getNetTotal()
						: BigDecimal.ZERO;
				totalsMap.put(serviceTypeName,
						totalsMap.getOrDefault(serviceTypeName, BigDecimal.ZERO).add(currentItemTotal));

			}
		}
		List<Map<String, Object>> finalResult = new ArrayList<>();
		for (Map.Entry<String, BigDecimal> entry : totalsMap.entrySet()) {
			Map<String, Object> row = new HashMap<>();
			row.put("serviceTypeName", entry.getKey());
			row.put("totalValue", entry.getValue());
			finalResult.add(row);
		}

		return finalResult;
	}

	private BigDecimal calculateNetTotal(Long quantity, BigDecimal amount, Double tax) {

		BigDecimal qty = quantity != null ? BigDecimal.valueOf(quantity) : BigDecimal.ZERO;
		BigDecimal price = amount != null ? amount : BigDecimal.ZERO;
		BigDecimal gross = qty.multiply(price);
		BigDecimal taxPercent = tax != null ? BigDecimal.valueOf(tax) : BigDecimal.ZERO;
		BigDecimal taxAmount = gross.multiply(taxPercent).divide(BigDecimal.valueOf(100));

		return gross.add(taxAmount);
	}

//
	public InvoiceDetailsEntity createInvoiceDetails(InvoiceDetailsEntity invoiceDetails) {
//		InvoiceDetailsEntity details = invoiceDetailsRepo.save(invoiceDetails);

//		if (invoiceDetails.getMarginAmount() == null) {
//			invoiceDetails.setMarginAmount(invoiceDetails.getAmount());
//		}
		if (invoiceDetails.getServiceTypeId() != null && !invoiceDetails.getServiceTypeId().equals(3L)) {
			invoiceDetails.setMarginAmount(invoiceDetails.getAmount());
			invoiceDetails.setBuyingPrice(BigDecimal.ZERO);
		} 
		System.out.println("Header ID before save: " + invoiceDetails.getInvoiceHeaderId());
		if (invoiceDetails.getInvoiceHeaderId() != null) {
			InvoiceHeaderEntity header = invoiceHeaderRepo.findById(invoiceDetails.getInvoiceHeaderId())
					.orElseThrow(() -> new RuntimeException("Header not found"));
			invoiceDetails.setInvoiceHeader(header);
			invoiceDetails.setInvoiceHeaderId(header.getInvoiceHeaderId());
		}

		BigDecimal netTotal = calculateNetTotal(invoiceDetails.getQuantity(), invoiceDetails.getAmount(),
				invoiceDetails.getTax());
		invoiceDetails.setNetTotal(netTotal);

//		invoiceDetails.
		InvoiceDetailsEntity saved = invoiceDetailsRepo.save(invoiceDetails);
//		invoiceDetailsRepo.

//		details.
		System.out.println("Saved object after DB save: " + saved);

		if (saved.getInvoiceHeaderId() != null) {
			paymentDetailsService.calculateSummaryPreview(saved.getInvoiceHeaderId());
		}

		return saved;
	}

	public List<InvoiceDetailsEntity> getInvoiceDetailsByInvoiceHeaderId(Long id) {

		return invoiceDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(id);
	}

	public InvoiceDetailsEntity updateInvoiceDetails(Long id, InvoiceDetailsEntity request) {

		InvoiceDetailsEntity existing = invoiceDetailsRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("Invoice Details are  not found with id: " + id));

		existing.setItemDescription(request.getItemDescription());
		existing.setQuantity(request.getQuantity());
		existing.setAmount(request.getAmount());
		existing.setTax(request.getTax());

		if (request.getServiceTypeId() != null && request.getServiceTypeId().equals(3L)) {

			existing.setMarginAmount(request.getMarginAmount() != null ? request.getMarginAmount() : BigDecimal.ZERO);
			existing.setBuyingPrice(request.getBuyingPrice() != null ? request.getBuyingPrice() : BigDecimal.ZERO);
		} else {
			existing.setBuyingPrice(BigDecimal.ZERO);
			existing.setMarginAmount(request.getAmount() != null ? request.getAmount() : BigDecimal.ZERO);
		}
		existing.setServiceTypeId(request.getServiceTypeId());

		existing.setSacCode(request.getSacCode());
		BigDecimal netTotal = calculateNetTotal(existing.getQuantity(), existing.getAmount(), existing.getTax());

		existing.setNetTotal(netTotal);
		InvoiceDetailsEntity updated = invoiceDetailsRepo.save(existing);

		Long headerId = updated.getInvoiceHeader().getInvoiceHeaderId();
		paymentDetailsService.calculateSummaryPreview(headerId);

		return updated;
	}

	public String deleteInvoiceDetails(Long invoiceDetailsId) {
		try {
			InvoiceDetailsEntity detail = invoiceDetailsRepo.findById(invoiceDetailsId)
					.orElseThrow(() -> new RuntimeException("Invoice item not found with id: " + invoiceDetailsId));
			Long headerId = detail.getInvoiceHeader().getInvoiceHeaderId();
			InvoiceHeaderEntity header = detail.getInvoiceHeader();

			BigDecimal totalBuyingPrice = invoiceDetailsRepo.getTotalBuyingPriceByHeaderId(headerId);
			BigDecimal totalMarginPrice = invoiceDetailsRepo.getTotalMarginAmountByHeaderId(headerId);

			if (header != null && header.getInvoiceDetails() != null) {
				header.getInvoiceDetails().remove(detail);
				invoiceHeaderRepo.save(header);
			}
			invoiceDetailsRepo.delete(detail);
			paymentDetailsService.calculateSummaryPreview(headerId);
			return "Invoice Details deleted successfully. Id: " + invoiceDetailsId;
		} catch (RuntimeException e) {
			throw new RuntimeException("Error while deleting invoice details: " + e.getMessage());
		} catch (Exception e) {
			throw new RuntimeException("Unexpected error occurred while deleting invoice details", e);
		}
	}

	public Long getHeaderIdByDetailId(Long detailId) {
		InvoiceDetailsEntity entity = invoiceDetailsRepo.findById(detailId)
				.orElseThrow(() -> new RuntimeException("Invoice detail not found"));
		return entity.getInvoiceHeader().getInvoiceHeaderId();
	}

}
