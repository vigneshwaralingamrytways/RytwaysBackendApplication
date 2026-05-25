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

import com.rytways.model.ExpenseSubCatagoryEntity;
import com.rytways.service.ExpenseSubCatagoryService;

@RequestMapping("/expenseSubCatagory")
@RestController


public class ExpenseSubCatagoryController {
	@Autowired 
	private ExpenseSubCatagoryService escs;
	
	@PostMapping("/create")
	public ResponseEntity<ExpenseSubCatagoryEntity> create(@RequestBody ExpenseSubCatagoryEntity exp) {
		return new ResponseEntity<>(escs.create(exp),HttpStatus.OK);
	}
	
	@GetMapping("/getall")
	public ResponseEntity<List<ExpenseSubCatagoryEntity>> getall() {
		return new ResponseEntity<>(escs.getallExpenseCatogory(),HttpStatus.OK);
	}
	
	@DeleteMapping("/delete/{id}")
	
	public void delete(@PathVariable long id) {
		escs.delete(id);
		
		
		
	}
}
