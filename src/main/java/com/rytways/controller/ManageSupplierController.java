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

import com.rytways.model.ManageSupplierEntity;
import com.rytways.service.ManageSupplierService;

@RestController
@RequestMapping("/supplier")
public class ManageSupplierController {

	
	@Autowired
	ManageSupplierService service;
	@GetMapping("/getall")
	public List<ManageSupplierEntity> getall() {
		return service .getall();
	}
	
	
	
	
	
	@PostMapping("/create")
	public ManageSupplierEntity create(@RequestBody ManageSupplierEntity supplier) {
		
		return service.cretae(supplier);
	
	}
	
	@DeleteMapping("/delete/{id}")
	public void delete(@PathVariable long id) {
		service.delete(id)
;	}
	
	
	
	
	
	
}
