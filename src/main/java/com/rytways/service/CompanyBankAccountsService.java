package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.CompanyBankAccountsEntity;
import com.rytways.repository.CompanyBankAccountsRepository;

@Service
public class CompanyBankAccountsService {
	@Autowired
	CompanyBankAccountsRepository companyBankAccountsRepo;

	public List<CompanyBankAccountsEntity> getAll() {
		return companyBankAccountsRepo.findAll();
	}

	public CompanyBankAccountsEntity save(CompanyBankAccountsEntity entity) {
//		entity.setCompanyName("RYTWAYS SOFTWARE TECHNOLOGIES PVT LTD");
		return companyBankAccountsRepo.save(entity);
	}

	public CompanyBankAccountsEntity update(Long id, CompanyBankAccountsEntity entity) {

		CompanyBankAccountsEntity existing = companyBankAccountsRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("Record not found"));

		entity.setCompanyBankAccountId(existing.getCompanyBankAccountId());

		return companyBankAccountsRepo.save(entity);
	}

	public void delete(Long id) {
		companyBankAccountsRepo.deleteById(id);
	}

}
