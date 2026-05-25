package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.SupplierMasterEntity;
import com.rytways.repository.SupplierMasterRepo;

@Service
public class SupplierMasterService {

	
	@Autowired
	private SupplierMasterRepo repo;
	
	
	public List<SupplierMasterEntity> getAllSupplier() {
		return repo.findAll();
	}
	
}
