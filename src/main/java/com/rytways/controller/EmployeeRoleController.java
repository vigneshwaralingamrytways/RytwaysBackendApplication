package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.EmployeeRole;
import com.rytways.model.Roles;
import com.rytways.service.EmployeeRoleService;

@RestController
@RequestMapping("/employeeRole")
public class EmployeeRoleController {

	@Autowired
	EmployeeRoleService emproleService;

	@PostMapping("/create")
	public ResponseEntity<Roles> create(@RequestBody Roles role) {

		return new ResponseEntity<>(emproleService.create(role), HttpStatus.OK);

	}

	@GetMapping("/getall")
	public ResponseEntity<List<Roles>> getall() {
		return new ResponseEntity<>(emproleService.getall(), HttpStatus.OK);
	}

	@DeleteMapping("/delete/{id}")
	public void delete(@PathVariable long id) {
		emproleService.delete(id);

	}

	@PostMapping("/searchEmployeeRole")
	public ResponseEntity<?> searchEmployeeRole(@RequestBody EmployeeRole filter) {
		return new ResponseEntity<>(emproleService.searchEmployeeRole(filter), HttpStatus.OK);
	}

}
