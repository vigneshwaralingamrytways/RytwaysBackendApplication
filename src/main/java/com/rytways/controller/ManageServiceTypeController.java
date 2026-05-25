package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.rytways.model.ManageServiceTypeEntity;
import com.rytways.service.ManageServiceTypeService;

@RestController
@RequestMapping("/serviceType")
public class ManageServiceTypeController {

	@Autowired
	private ManageServiceTypeService manageServiceTypeService;

	@GetMapping("/getAllServiceType")
	public List<ManageServiceTypeEntity> getAllServiceType() {
		return manageServiceTypeService.getAllServiceType();
	}

	@PostMapping("/createServiceType")
	public ManageServiceTypeEntity createServiceType(@RequestBody ManageServiceTypeEntity serviceType) {
		return manageServiceTypeService.createServiceType(serviceType);
	}

	@DeleteMapping("/delete/{serviceTypeId}")
	public String deleteServiceType(@PathVariable Long serviceTypeId) {
		return manageServiceTypeService.deleteServiceType(serviceTypeId);
	}
}
