package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.BankTransaction;
import com.rytways.service.BankTransactionService;

@RequestMapping("/bankTransaction")
@RestController
public class BankTransactionController {
	@Autowired
	BankTransactionService service;

	@GetMapping("/getAll")
	public List<BankTransaction> getAll() {
		return service.getAll();
	}

}
