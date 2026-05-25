package com.rytways.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ManageCustomerEntity;
import com.rytways.service.ManageCustomerService;

@RestController
@RequestMapping("/customer")
public class ManageCustomerController {

	@Autowired
	private ManageCustomerService service;

	@PostMapping("/create")
	public ResponseEntity<ManageCustomerEntity> createCustomer(@Valid @RequestBody ManageCustomerEntity customer) {
		return new ResponseEntity<>(service.saveOrUpdateCustomer(customer), HttpStatus.OK);
	}
	@PutMapping("/update/{id}")
    public ResponseEntity<ManageCustomerEntity> updateCustomer(@PathVariable Long id, @Valid @RequestBody ManageCustomerEntity customer) {
        customer.setCustomerId(id); // URL-la vara ID-ai entity-ku set panrom
        return new ResponseEntity<>(service.saveOrUpdateCustomer(customer), HttpStatus.OK);
    }

	@GetMapping("/getall")
	public ResponseEntity<List<ManageCustomerEntity>> getAllCustomers() {
		return new ResponseEntity<>(service.getAllCustomers(), HttpStatus.OK);
	}

	@DeleteMapping("/delete/{id}")
	public void deleteCustomer(@PathVariable Long id) {
		service.deleteCustomer(id);

	}
}
