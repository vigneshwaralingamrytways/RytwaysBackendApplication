package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ProjectTypeEntity;
import com.rytways.service.ProjectTypeService;

@RequestMapping("projectType")
@RestController
public class ProjectTypeController {

	
	@Autowired
	ProjectTypeService service;
	
	
	@GetMapping("/getall")
	public List<ProjectTypeEntity> getall() {
		return service.getall();
	}
}
