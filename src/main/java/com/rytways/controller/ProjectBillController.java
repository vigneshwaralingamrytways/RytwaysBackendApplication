package com.rytways.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ProjectBillEntity;
import com.rytways.service.ManageProjectService;
import com.rytways.service.ProjectBillService;

@RestController
@RequestMapping("/projectBill/")
public class ProjectBillController {

	@Autowired
	ProjectBillService projectBillService;
	@Autowired
	ManageProjectService manageProjectService;

	@GetMapping("getBill/{projectId}")
	public List<Map<String, Object>> getAllBill(@PathVariable Long projectId) {

		return projectBillService.getByProjectBillId(projectId);
	}

	@PostMapping("createBill")
	public ProjectBillEntity createBill(@RequestBody ProjectBillEntity project) {
//		Long projectId, Long invoiceHeaderId, BigDecimal utilizedAmount
		return manageProjectService.createBill(project.getProjectId(), project.getInvoiceHeaderId(),
				project.getUtilizedAmount());
	}

	@PostMapping("deleteBill")
	public String deleteBill(@RequestBody ProjectBillEntity project) {
		return projectBillService.deleteBill(project);
	}

	@PostMapping("updateBill")
	public ProjectBillEntity updateBill(@RequestBody ProjectBillEntity project) {
		return projectBillService.updateBill(project);
	}
}
