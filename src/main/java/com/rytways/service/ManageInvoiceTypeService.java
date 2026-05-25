package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ManageInvoiceTypeEntity;
import com.rytways.repository.ManageInvoiceTypeRepo;

@Service
public class ManageInvoiceTypeService {

	@Autowired
	ManageInvoiceTypeRepo manageInvoiceTypeRepo;

	public ManageInvoiceTypeEntity CreateInvoiceType(ManageInvoiceTypeEntity invoiceType) {
		return manageInvoiceTypeRepo.save(invoiceType);
	}

	public List<ManageInvoiceTypeEntity> getAllInvoiceType() {
		return manageInvoiceTypeRepo.findAll();
	}

	public String deleteInvoiceType(Long invoiceTypeId) {
		manageInvoiceTypeRepo.deleteById(invoiceTypeId);
		return "invoice type is deleted id:"+invoiceTypeId;
	}
}
