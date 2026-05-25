package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ProjectCatagoryEntity;
import com.rytways.service.ProjectCatagoryService;

@RestController
@RequestMapping("/projectCategory")
public class ProjectCatagoryController {

	@Autowired
    private ProjectCatagoryService service;

    @GetMapping("/getall")
    public List<ProjectCatagoryEntity> getAll() {
        return service.getall();
    }
	
}
