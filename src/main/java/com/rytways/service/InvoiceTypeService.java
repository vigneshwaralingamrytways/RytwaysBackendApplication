package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.InvoiceType;
import com.rytways.repository.InvoiceTypeRepo;

@Service
public class InvoiceTypeService {
	@Autowired
	private InvoiceTypeRepo invoiceTypeRepo;

	public List<InvoiceType> getAll() {
		return invoiceTypeRepo.findAll();
	}

}
