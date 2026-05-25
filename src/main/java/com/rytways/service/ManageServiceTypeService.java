package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ManageServiceTypeEntity;
import com.rytways.repository.ManageServiceTypeRepository;

@Service
public class ManageServiceTypeService {

	@Autowired
	private ManageServiceTypeRepository manageServiceTypeRepository;

	public ManageServiceTypeEntity createServiceType(ManageServiceTypeEntity serviceType) {
		return manageServiceTypeRepository.save(serviceType);
	}

	public List<ManageServiceTypeEntity> getAllServiceType() {
		return manageServiceTypeRepository.findAll();
	}

	public String deleteServiceType(Long serviceTypeId) {
		manageServiceTypeRepository.deleteById(serviceTypeId);
		return "Service Type is deleted id: " + serviceTypeId;
	}
}
