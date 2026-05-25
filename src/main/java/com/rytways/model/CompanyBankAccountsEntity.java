package com.rytways.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import lombok.Data;

@Data
@Entity
public class CompanyBankAccountsEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long companyBankAccountId;
	// company or vender name
//	@ManyToOne
//	@JoinColumn(name = "reference_id")
//	private CompanyEntity company;
	@Column(name = "company_id")
	private Long companyId;

	@ManyToOne
	@JoinColumn(name = "company_id", referencedColumnName = "company_id", insertable = false, updatable = false)
	private CompanyMaster company;
//	private String companyName;
	private String bankName;
	private String accountNo;
	private String ifscCode;
	private String address;
	private String contactPerson;
	private String emailId;
	// company or vendar
//	private String referenceType;

}
