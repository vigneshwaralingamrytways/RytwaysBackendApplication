package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.Data;

@Data
@Entity
public class BankStatementsEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long bankStatementId;
	private String month;
	private String year;
	private String description;
	private String fileName;
	private String generatedFileName;
	private String filePath;
	@ManyToOne
	@JoinColumn(name = "company_bank_accounts_entity")
	private CompanyBankAccountsEntity companyBankAccounts;

}
