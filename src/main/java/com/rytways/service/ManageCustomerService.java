package com.rytways.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.rytways.model.ManageCustomerEntity;
import com.rytways.repository.ManageCustomerRepo;

@Service
public class ManageCustomerService {

	@Autowired
	private ManageCustomerRepo manageCustomerRepo;

	public ManageCustomerEntity saveOrUpdateCustomer(ManageCustomerEntity customer) {
//		String name = customer.getCustomerName();
//		String prefix = name.replaceAll("\\s+", "").toUpperCase();
//
//		if (prefix.length() >= 4) {
//			prefix = prefix.substring(0, 4);
//		} else {
//			prefix = String.format("%-4s", prefix).replace(' ', 'X');
//		}
//		long count = manageCustomerRepo.count() + 1;
//		String number = String.format("%03d", count);
//		String customerCode = prefix + number;
//
//		customer.setCustomerCode(customerCode);
		if (customer.getGstNo() != null) {
			Optional<ManageCustomerEntity> existingGst = manageCustomerRepo.findByGstNo(customer.getGstNo());
			if (existingGst.isPresent() && !existingGst.get().getCustomerId().equals(customer.getCustomerId())) {
				throw new RuntimeException("GST already exists for another customer");
			}
		}
		if (customer.getPanNo() != null) {
			Optional<ManageCustomerEntity> existingPan = manageCustomerRepo.findByPanNo(customer.getPanNo());
			if (existingPan.isPresent() && !existingPan.get().getCustomerId().equals(customer.getCustomerId())) {
				throw new RuntimeException("PAN already exists for another customer");
			}
		}
		return manageCustomerRepo.save(customer);
	}

	public List<ManageCustomerEntity> getAllCustomers() {
	    return manageCustomerRepo.findAll(Sort.by(Sort.Direction.ASC, "customerName"));
	}

	public void deleteCustomer(Long id) {
		manageCustomerRepo.deleteById(id);
	}
}