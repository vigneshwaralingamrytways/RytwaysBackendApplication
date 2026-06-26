package com.rytways.controller;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.InvoiceHeaderEntity;
import com.rytways.model.PaymentDetailsEntity;
import com.rytways.service.InvoiceHeaderService;

@RestController
@RequestMapping("/invoiceHeader")
public class InvoiceHeaderController {

	@Autowired
	private InvoiceHeaderService invoiceHeaderService;

	@PostMapping("/search")
	public List<Map<String, Object>> searchInvoices(@RequestBody Map<String, Object> payload) {
//		Long customerId = payload.get("customerId") != null ? Long.valueOf(payload.get("customerId").toString()) : null;

		LocalDate fromDate = null;
		if (payload.get("fromDate") != null && !payload.get("fromDate").toString().isEmpty()) {
			fromDate = LocalDate.parse(payload.get("fromDate").toString());
		}

		LocalDate toDate = null;
		if (payload.get("toDate") != null && !payload.get("toDate").toString().isEmpty()) {
			toDate = LocalDate.parse(payload.get("toDate").toString());
		}
		String typeOfHeader = "";

		if (payload.get("typeOfHeader") != null && !payload.get("typeOfHeader").toString().isEmpty()) {

			typeOfHeader = payload.get("typeOfHeader").toString();
		}

		return invoiceHeaderService.searchInvoices(typeOfHeader,fromDate, toDate);

	}

	@GetMapping("/getAll")
	public ResponseEntity<List<InvoiceHeaderEntity>> getAllInvoiceHeader() {
		return new ResponseEntity<>(invoiceHeaderService.getAllInvoiceHeader(), HttpStatus.OK);
	}

	@PostMapping("/getAll")
	public ResponseEntity<List<Map<String, Object>>> getAllByTypeOfHeader(@RequestBody Map<String, String> map) {

		String typeOfInvoiceHeader = map.get("type");
		String isFilter = map.get("isFilter");
		List<Map<String, Object>> data = invoiceHeaderService.getAllInvoiceHeaderByTypeOfHeader(typeOfInvoiceHeader,
				isFilter);
		System.out.println(" list of invoice:" + data);
		return new ResponseEntity<>(data, HttpStatus.OK);
	}

	@GetMapping("/getAllInvoiceByCustomerId/{customerId}")
	public ResponseEntity<List<Map<String, Object>>> getAllByCustomrId(@PathVariable Long customerId) {
		List<Map<String, Object>> data = invoiceHeaderService.getAllInvoiceHeaderByCustomer(customerId);
		System.out.println(" list of invoice:" + data);
		return new ResponseEntity<>(data, HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<InvoiceHeaderEntity> createinvoiceHeader(@RequestBody InvoiceHeaderEntity invoiceHeader) {

		return new ResponseEntity<>(invoiceHeaderService.createInvoiceHeader(invoiceHeader), HttpStatus.OK);
	}

	@PutMapping("/update/{invoiceHeaderid}")
	public ResponseEntity<InvoiceHeaderEntity> updateInvoiceHeader(@PathVariable Long invoiceHeaderid,
			@RequestBody InvoiceHeaderEntity invoiceHeader) {

		return new ResponseEntity<>(invoiceHeaderService.updateInvoiceHeader(invoiceHeaderid, invoiceHeader),
				HttpStatus.OK);
	}

	@DeleteMapping("/delete/{invoiceHeaderid}")
	public ResponseEntity<String> deleteInvoiceHeader(@PathVariable Long invoiceHeaderid) {
		invoiceHeaderService.deleteInvoiceHeader(invoiceHeaderid);
		return new ResponseEntity<>("Invoice deleted successfully", HttpStatus.OK);
	}

	@PostMapping("/copy/{invoiceHeaderId}")
	public InvoiceHeaderEntity copyInvoice(@PathVariable Long invoiceHeaderId) {
		return invoiceHeaderService.copyInvoice(invoiceHeaderId);
	}

	@GetMapping("/getGrandNetTotal/{typeOfInvoiceHeader}")
	public BigDecimal getGrandTotal(@PathVariable String typeOfInvoiceHeader) {
		return invoiceHeaderService.getAllNetTotal(typeOfInvoiceHeader);
	}

	@GetMapping("/getTotalNetRevenue")
	public BigDecimal getRevenueTotal() {
		return invoiceHeaderService.getNetRevenueTotal();
	}

	@GetMapping("/print/{invoiceHeaderId}")
	public ResponseEntity<byte[]> printInvoice(@PathVariable Long invoiceHeaderId) {
		try {
			byte[] pdfContents = invoiceHeaderService.genretaepdf(invoiceHeaderId);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_PDF);
			headers.setContentDispositionFormData("inline", "Invoice_" + invoiceHeaderId + ".pdf");
			headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

			return new ResponseEntity<>(pdfContents, headers, HttpStatus.OK);
		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("/printPurchaseOrder/{invoiceHeaderId}")
	public ResponseEntity<byte[]> printPurchasedOrder(@PathVariable Long invoiceHeaderId) {
		try {
			byte[] pdfContents = invoiceHeaderService.generatePurchaseOrderPdf(invoiceHeaderId);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_PDF);
			headers.setContentDispositionFormData("inline", "Purchase_Order_" + invoiceHeaderId + ".pdf");
			headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

			return new ResponseEntity<>(pdfContents, headers, HttpStatus.OK);
		} catch (Exception e) {
			e.printStackTrace();
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("/download/excel")
	public ResponseEntity<InputStreamResource> downloadExcel() throws IOException {

		ByteArrayInputStream in = invoiceHeaderService.generateExcel();

		HttpHeaders headers = new HttpHeaders();
		headers.add("Content-Disposition", "attachment; filename=Sales_GST_Report.xlsx");

		return ResponseEntity.ok().headers(headers)
				.contentType(
						MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
				.body(new InputStreamResource(in));
	}

	@GetMapping("/download/excel/purchase")
	public ResponseEntity<InputStreamResource> downloaPurchasedExcel() throws IOException {

		ByteArrayInputStream in = invoiceHeaderService.generatePurchaseExcel();

		HttpHeaders headers = new HttpHeaders();
		headers.add("Content-Disposition", "attachment; filename=Purchase_GST_Report.xlsx");

		return ResponseEntity.ok().headers(headers)
				.contentType(
						MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
				.body(new InputStreamResource(in));
	}

	@PostMapping("/gstReport")
	public List<PaymentDetailsEntity> getGstReport(@RequestBody Map<String, Object> payload) {
		LocalDate fromDate = null;
		if (payload.get("fromDate") != null && !payload.get("fromDate").toString().trim().isEmpty()) {
			fromDate = LocalDate.parse(payload.get("fromDate").toString().trim());
		}

		LocalDate toDate = null;
		if (payload.get("toDate") != null && !payload.get("toDate").toString().trim().isEmpty()) {
			toDate = LocalDate.parse(payload.get("toDate").toString().trim());
		}

		return invoiceHeaderService.getGstReportSummaryFiltered(fromDate, toDate);
	}

//	@GetMapping("/gstReport")
//	public List<PaymentDetailsEntity> getGstReport() {
//		return invoiceHeaderService.getGstReportSummary();
//	}

//	@GetMapping("/download/excel/combinedGstReport")
//	public ResponseEntity<InputStreamResource> downloadCombinedGstReport() throws IOException {
//
//		ByteArrayInputStream in = invoiceHeaderService.generateCombinedGstExcel();
//
//		HttpHeaders headers = new HttpHeaders();
//		headers.add("Content-Disposition", "attachment; filename=Combined_GST_Report.xlsx");
//
//		return ResponseEntity.ok().headers(headers)
//				.contentType(
//						MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
//				.body(new InputStreamResource(in));
//	}
	@PostMapping("/download/excel/combinedGstReport")
	public ResponseEntity<InputStreamResource> downloadCombinedGstReport(@RequestBody Map<String, String> payload)
			throws IOException {

		LocalDate start = null;
		if (payload.get("fromDate") != null && !payload.get("fromDate").trim().isEmpty()) {
			start = LocalDate.parse(payload.get("fromDate").trim());
		}

		LocalDate end = null;
		if (payload.get("toDate") != null && !payload.get("toDate").trim().isEmpty()) {
			end = LocalDate.parse(payload.get("toDate").trim());
		}

		ByteArrayInputStream in = invoiceHeaderService.generateCombinedGstExcel(start, end);

		HttpHeaders headers = new HttpHeaders();
		headers.add("Content-Disposition", "attachment; filename=Combined_GST_Report.xlsx");

		return ResponseEntity.ok().headers(headers)
				.contentType(
						MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
				.body(new InputStreamResource(in));
	}

	@GetMapping("/salesPerformance")
	public ResponseEntity<List<Map<String, Object>>> getMonthlyGross() {
		return ResponseEntity.ok(invoiceHeaderService.getCategoryMonthWiseGrossAmount());
	}

	@GetMapping("/salesAgingReport/{referenceType}")
	public ResponseEntity<List<Map<String, BigDecimal>>> getSalesAgingReport(@PathVariable String referenceType) {
		List<Map<String, BigDecimal>> report = invoiceHeaderService.getSalesAgingReport(referenceType);
		return ResponseEntity.ok(report);
	}

	@PostMapping("/getGstFilteredData")
	public ResponseEntity<Map<String, List<Map<String, Object>>>> getGstFilteredData(
			@RequestBody Map<String, Object> payload) {
		LocalDate fromDate = null;
		if (payload.get("fromDate") != null && !payload.get("fromDate").toString().trim().isEmpty()) {
			fromDate = LocalDate.parse(payload.get("fromDate").toString().trim());
		}

		LocalDate toDate = null;
		if (payload.get("toDate") != null && !payload.get("toDate").toString().isEmpty()) {
			toDate = LocalDate.parse(payload.get("toDate").toString().trim());
		}

		Map<String, List<Map<String, Object>>> filteredData = invoiceHeaderService.getGstFilteredSummaryData(fromDate,
				toDate);
		return new ResponseEntity<>(filteredData, HttpStatus.OK);
	}

}
