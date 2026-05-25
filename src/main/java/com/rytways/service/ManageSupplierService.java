package com.rytways.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ManageCustomerEntity;
import com.rytways.model.ManageSupplierEntity;
import com.rytways.repository.ManageSupplierRepo;

@Service
public class ManageSupplierService {

	@Autowired
	ManageSupplierRepo repo;

	public List<ManageSupplierEntity> getall() {
		return repo.findAll();
	}

	public ManageSupplierEntity cretae(ManageSupplierEntity supplier) {

		if (supplier.getGstNo() != null) {
			Optional<ManageSupplierEntity> existingGst = repo.findByGstNo(supplier.getGstNo());
			if (existingGst.isPresent() && !existingGst.get().getSupplierId().equals(supplier.getSupplierId())) {
				throw new RuntimeException("GST already exists for another supllier");
			}
		}
		if (supplier.getPanNo() != null) {
			Optional<ManageSupplierEntity> existingPan = repo.findByPanNo(supplier.getPanNo());
			if (existingPan.isPresent() && !existingPan.get().getSupplierId().equals(supplier.getSupplierId())) {
				throw new RuntimeException("PAN already exists for another supllier");
			}
		}
		return repo.save(supplier);
	}

	public void delete(long id) {
		repo.deleteById(id);
	}

}
