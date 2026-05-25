package com.rytways.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.InvoiceDetailsEntity;
import com.rytways.service.InvoiceDetailsService;
import com.rytways.service.PaymentDetailsService;

@RestController
@RequestMapping("/invoiceDetails")
public class InvoiceDetailsController {

	@Autowired
	private InvoiceDetailsService invoiceDetailsService;

	@Autowired
	private PaymentDetailsService paymentDetailsService;

	@GetMapping("/getAll")
	public ResponseEntity<List<InvoiceDetailsEntity>> getAllInvoiceDetails() {
		List<InvoiceDetailsEntity> details = invoiceDetailsService.getAllInvoiceDetails();

		return new ResponseEntity<>(details, HttpStatus.OK);
	}

	@GetMapping("/getAllServiceTypesNetTotal/{type}")
	public ResponseEntity<List<Map<String, Object>>> getServiceTypeTotals(@PathVariable String type) {
		List<Map<String, Object>> totals = invoiceDetailsService.getAllServiceTypeTotals(type);
		return ResponseEntity.ok(totals);
	}

	@PostMapping("/getAllServiceTypeByFinancialYeer")

	public ResponseEntity<List<Map<String, Object>>> getServiceTypeTotalsByYear(@RequestBody Map<String, String> map) {
		String type = map.get("type");
		String year = map.get("year");
		List<Map<String, Object>> totals = invoiceDetailsService.getAllServiceTypeTotalsByYear(type, year);
		return ResponseEntity.ok(totals);
	}

	@PostMapping("/create")
	public ResponseEntity<InvoiceDetailsEntity> createInvoiceDetails(@RequestBody InvoiceDetailsEntity invoiceDetails) {
		InvoiceDetailsEntity created = invoiceDetailsService.createInvoiceDetails(invoiceDetails);
//		paymentDetailsService.calculateSummary(created.getInvoiceHeaderId());

		return new ResponseEntity<>(created, HttpStatus.OK);
	}

	@PutMapping("/update/{id}")
	public ResponseEntity<InvoiceDetailsEntity> updateInvoiceDetails(@PathVariable Long id,
			@RequestBody InvoiceDetailsEntity invoiceDetails) {
		InvoiceDetailsEntity updated = invoiceDetailsService.updateInvoiceDetails(id, invoiceDetails);
//		paymentDetailsService.calculateSummary(updated.getInvoiceHeaderId());

		return new ResponseEntity<>(updated, HttpStatus.OK);
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<String> deleteInvoiceDetails(@PathVariable Long id) {

		try {
			invoiceDetailsService.deleteInvoiceDetails(id);
//		paymentDetailsService.calculateSummary(headerId);
			return new ResponseEntity<>("Invoice details deleted successfully " + id, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>("Delete failed: id" + id + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

}
