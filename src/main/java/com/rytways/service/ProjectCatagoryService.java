package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ProjectCatagoryEntity;
import com.rytways.repository.ProjectCatagoryRepo;

@Service
public class ProjectCatagoryService {
@Autowired
ProjectCatagoryRepo repo;





public List<ProjectCatagoryEntity> getall() {
	return repo.findAll();
}
}
