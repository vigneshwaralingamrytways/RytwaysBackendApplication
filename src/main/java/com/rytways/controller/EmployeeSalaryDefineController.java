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

import com.rytways.model.EmployeeSalaryDefineEntity;
import com.rytways.service.EmployeeSalaryDefineService;

@RequestMapping("/salaryDefine")
@RestController
public class EmployeeSalaryDefineController {

	@Autowired
	EmployeeSalaryDefineService service;

	@GetMapping("/getall")
	public List<EmployeeSalaryDefineEntity> getall() {
		return service.getall();
	}

	@PostMapping("/create")
	public EmployeeSalaryDefineEntity create(@RequestBody EmployeeSalaryDefineEntity salaryDefine) {
		return service.create(salaryDefine);
	}

	@PutMapping("/update/{id}")
	public EmployeeSalaryDefineEntity update(@PathVariable long id,
			@RequestBody EmployeeSalaryDefineEntity salaryDefine) {
		return service.update(id, salaryDefine);
	}

	@DeleteMapping("/delete/{id}")
	public void delete(@PathVariable long id) {
		service.delete(id);
	}

}
