package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ManageInvoiceTypeEntity;
import com.rytways.service.ManageInvoiceTypeService;

@RequestMapping("/invoiceType")
@RestController
public class InvoiceTypeController {

	@Autowired
	ManageInvoiceTypeService manageInvoiceTypeService;

	@GetMapping("/getAllInvoiceType")
	public List<ManageInvoiceTypeEntity> getAllInvoiceType() {
		return manageInvoiceTypeService.getAllInvoiceType();
	}

	@PostMapping("/createInvoiceType")
	public ManageInvoiceTypeEntity create(@RequestBody ManageInvoiceTypeEntity invoiceType) {
		return manageInvoiceTypeService.CreateInvoiceType(invoiceType);
	}

	@DeleteMapping("/delete/{invoiceTypeId}")
	public String DeleteInvoiceType(@PathVariable Long invoiceTypeId) {
		return manageInvoiceTypeService.deleteInvoiceType(invoiceTypeId);
	}

}
