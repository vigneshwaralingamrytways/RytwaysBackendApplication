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

import com.rytways.model.ComponentTypeMaster;
import com.rytways.service.ComponentypeService;

@RestController
@RequestMapping("/componentType")
public class ComponentTypeController {

	
	@Autowired
	ComponentypeService service;
	
	
	@GetMapping("/getall")
	public List<ComponentTypeMaster> getall() {
		return service.getall();
	}
	
	@PostMapping("/create")
	public ComponentTypeMaster create(@RequestBody ComponentTypeMaster comptype) {
		return service.create(comptype);
	}
	
	@DeleteMapping("/delete/{id}")
	public void delete(@PathVariable long id) {
		service.delete(id);
	}
}
