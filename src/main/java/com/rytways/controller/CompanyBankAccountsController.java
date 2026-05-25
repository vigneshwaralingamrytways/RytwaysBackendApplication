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

import com.rytways.model.CompanyBankAccountsEntity;
import com.rytways.service.CompanyBankAccountsService;

@RestController
@RequestMapping("/companyBankAccounts")
public class CompanyBankAccountsController {

	@Autowired
	private CompanyBankAccountsService companyBankAccountsService;

	@GetMapping("/getAll")
	public List<CompanyBankAccountsEntity> getAll() {
		return companyBankAccountsService.getAll();
	}

	@PostMapping("/create")
	public CompanyBankAccountsEntity save(@RequestBody CompanyBankAccountsEntity entity) {
		CompanyBankAccountsEntity comp = companyBankAccountsService.save(entity);
//		comp.setCustomer(entity.getCustomer());
		return comp;
	}

	@PutMapping("/update/{id}")
	public CompanyBankAccountsEntity update(@PathVariable Long id, @RequestBody CompanyBankAccountsEntity entity) {
		return companyBankAccountsService.update(id, entity);
	}

	@DeleteMapping("/delete/{id}")
	public void delete(@PathVariable Long id) {
		companyBankAccountsService.delete(id);
	}

}
