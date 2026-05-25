package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.SupplierMasterEntity;
import com.rytways.service.SupplierMasterService;

@RequestMapping("/supplier")
@RestController
public class SupplierMasterController {
	@Autowired
	private SupplierMasterService service;
	
	@GetMapping("/getAll")
	public List<SupplierMasterEntity> getAllSupplier() {
		return service.getAllSupplier();
	}
}
