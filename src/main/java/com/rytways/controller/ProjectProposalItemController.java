package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ProjectProposalItemEntity;
import com.rytways.service.projectProposalItemService;

@RequestMapping("/projectProposalItem")
@RestController

public class ProjectProposalItemController {

	@Autowired
	projectProposalItemService projectProposalItemService;

	@GetMapping("/getAllItem")
	public List<ProjectProposalItemEntity> getAllItem() {
		return projectProposalItemService.getAll();
	}

	@PostMapping("/createItem")
	public ProjectProposalItemEntity create(@RequestBody ProjectProposalItemEntity proposalItem) {
		return projectProposalItemService.create(proposalItem);
	}

	@DeleteMapping("/delete/{ProjectProposalItemId}")
	public void deleteItem(@PathVariable Long ProjectProposalItemId) {
		projectProposalItemService.delete(ProjectProposalItemId);
	}

}
