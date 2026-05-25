package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ProjectTypeEntity;
import com.rytways.repository.ProjectTypeRepo;

@Service
public class ProjectTypeService {

	
	@Autowired
	ProjectTypeRepo repo;
	
	
	public ProjectTypeEntity create(ProjectTypeEntity projectType) {
		return repo.save(projectType);
	}
	public List<ProjectTypeEntity> getall() {
		return repo.findAll();
	}
}
