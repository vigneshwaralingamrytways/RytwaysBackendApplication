package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.CustomerCatagoryEntity;
import com.rytways.service.CustomerCatagoryService;

@RestController
@RequestMapping("/customerCatagory")
public class CustomerCatagoryController {

	@Autowired
	CustomerCatagoryService service;

	@PostMapping("/create")
	public CustomerCatagoryEntity create(@RequestBody CustomerCatagoryEntity entity) {
		return service.save(entity);
	}

	@GetMapping("/getAll")
	public List<CustomerCatagoryEntity> getAll() {
		return service.getAll();
	}

	@PutMapping("update/{id}")
	public CustomerCatagoryEntity update(@PathVariable Long id, @RequestBody CustomerCatagoryEntity entity) {
		return service.update(id, entity);
	}

	@DeleteMapping("/delete/{id}")
	public String delete(@PathVariable Long id) {
		service.delete(id);
		return "Customer Category deleted successfully" + id;
	}

}
