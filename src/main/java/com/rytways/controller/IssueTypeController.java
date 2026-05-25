package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.rytways.model.IssueTypeEntity;
import com.rytways.service.IssueTypeService;

@RestController
@RequestMapping("/issueType")
public class IssueTypeController {

	@Autowired
	private IssueTypeService issueTypeService;

	@PostMapping("/create")
	public IssueTypeEntity createIssueType(@RequestBody IssueTypeEntity issueType) {
		return issueTypeService.saveIssueType(issueType);
	}

	@GetMapping("/getAll")
	public List<IssueTypeEntity> getAllIssueTypes() {
		return issueTypeService.getAllIssueTypes();
	}

	@DeleteMapping("/delete/{id}")
	public String deleteIssueType(@PathVariable Long id) {
		issueTypeService.deleteIssueType(id);
		return "Issue Type Deleted Successfully";
	}
	@PutMapping("/update/{id}")
	public IssueTypeEntity updateIssueType(@PathVariable Long id,
	                                       @RequestBody IssueTypeEntity issueType) {
	    return issueTypeService.updateIssueType(id, issueType);
	}
}