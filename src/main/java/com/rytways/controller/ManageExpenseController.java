package com.rytways.controller;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ManageExpenseEntity;
import com.rytways.service.ManageExpenseService;

@RequestMapping("manageExpense")
@RestController
public class ManageExpenseController {
	@Autowired
	ManageExpenseService service;

//	@GetMapping("/getall")
//	public ResponseEntity<Map<Long, List<MakePaymentEntity>>> getall() {
//		return new ResponseEntity<>(service.getall(), HttpStatus.OK);
//	}

	@GetMapping("/getTotalExpense")
	public ResponseEntity<BigDecimal> getTotalExpenseAmountll() {
		return new ResponseEntity<>(service.getTotalExpenseAmount(), HttpStatus.OK);
	}

	@GetMapping("/getall")
	public ResponseEntity<List<ManageExpenseEntity>> getall() {
		return new ResponseEntity<>(service.getall(), HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<ManageExpenseEntity> create(@RequestBody ManageExpenseEntity exp) {
		return new ResponseEntity<>(service.create(exp), HttpStatus.OK);
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<String> delete(@PathVariable long id) {
		service.delete(id);
		return new ResponseEntity<>("Expense deleted successfully", HttpStatus.OK);
	}

	@PutMapping("/update/{id}")
	public ResponseEntity<ManageExpenseEntity> updateExpense(@PathVariable Long id,
			@RequestBody ManageExpenseEntity expense) {

		return new ResponseEntity<>(service.updateExpense(id, expense), HttpStatus.OK);
	}

	@GetMapping("/download/excel")
	public ResponseEntity<InputStreamResource> downloadExcel() throws IOException {
		ByteArrayInputStream in = service.generateExpenseExcel();

		HttpHeaders headers = new HttpHeaders();
		headers.add("Content-Disposition", "attachment; filename=Expense_Report.xlsx");

		return ResponseEntity.ok().headers(headers)
				.contentType(
						MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
				.body(new InputStreamResource(in));
	}

}
