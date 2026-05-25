package com.rytways.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.SalaryUpdateEntity;
import com.rytways.service.SalaryUpdateService;

@RequestMapping("/salaryUpdate")
@RestController
public class SalaryUpdateController {

	@Autowired
	private SalaryUpdateService service;

	@GetMapping("/getall")
	public List<SalaryUpdateEntity> getAll() {
		return service.getall();
	}

	@GetMapping("/getByEmployee/{employeeId}")
	public List<SalaryUpdateEntity> getByEmployee(@PathVariable Long employeeId) {
		return service.getByEmployee(employeeId);
	}

	@PostMapping("/create/{salaryAssignId}/{newValue}/{year}/{month}")
	public SalaryUpdateEntity updateSalary(@PathVariable Long salaryAssignId, @PathVariable Double newValue,
			@PathVariable int year, @PathVariable int month) {
		LocalDate date = LocalDate.of(year, month, 1);
		return service.create(salaryAssignId, newValue, date);
	}

	@GetMapping("month/{empId}/{date}")
	public List<SalaryUpdateEntity> getMonthWiseEmployeeUpdateSalry(@PathVariable Long empId,
			@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
		return service.getmonthWiseSalaryUpdate(empId, date);
	}
}
