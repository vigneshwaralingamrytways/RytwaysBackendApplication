package com.rytways.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ManageEmployeeEntity;
import com.rytways.model.MarkAttendenceEntity;
import com.rytways.service.ManageEmployeeService;

@RestController
@RequestMapping("/manageEmployee")
public class ManageEmployeeControler {

	@Autowired
	ManageEmployeeService service;

	@GetMapping("/getall")
	public ResponseEntity<List<ManageEmployeeEntity>> getall() {
		return new ResponseEntity<>(service.getall(), HttpStatus.OK);
	}

	@PostMapping("/getAttendence")
	public ResponseEntity<List<MarkAttendenceEntity>> getAttendence(@RequestBody Map<String, String> personName) {

		return new ResponseEntity<>(service.getAttendenceOfEmp(personName.get("personName")), HttpStatus.OK);

	}

	@PostMapping("/create")
	public ResponseEntity<ManageEmployeeEntity> create(@RequestBody ManageEmployeeEntity employee) {

		return new ResponseEntity<>(service.create(employee), HttpStatus.OK);

	}

	@PostMapping("/update")
	public ResponseEntity<ManageEmployeeEntity> update(@RequestBody ManageEmployeeEntity employee) {

		return new ResponseEntity<>(service.update(employee), HttpStatus.OK);

	}

	@DeleteMapping("/delete/{id}")

	public void delte(@PathVariable long id) {
		service.delete(id);
	}

	@GetMapping("/printPayslip/{id}/{date}")
	public ResponseEntity<byte[]> printPayslip(@PathVariable Long id,
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @PathVariable LocalDate date) throws Exception {
		return service.getPayslipPdf(id, date);

	}

}
