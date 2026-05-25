package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ProjectProposalItemEntity;
import com.rytways.repository.ProjectProposalItemRepo;

@Service
public class projectProposalItemService {

	@Autowired
	ProjectProposalItemRepo projectProposalItemRepo;

	public List<ProjectProposalItemEntity> getAll() {
		return projectProposalItemRepo.findAll();
	}

	public ProjectProposalItemEntity create(ProjectProposalItemEntity proposal) {

		return projectProposalItemRepo.save(proposal);
	}

	public void delete(Long projectProposalItemId) {
		projectProposalItemRepo.deleteById(projectProposalItemId);
	}
	
	
}
