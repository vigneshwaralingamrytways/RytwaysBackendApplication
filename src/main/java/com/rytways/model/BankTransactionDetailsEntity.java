package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.DecimalMin;

import lombok.Data;

@Data
@Entity

public class BankTransactionDetailsEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)

	private Long transactionId;
	private LocalDate transactionDate;
	// amount+tds

	@DecimalMin(value = "0.0", inclusive = true, message = "totalAmount cannot be negative")
	private BigDecimal totalAmount;

	@DecimalMin(value = "0.0", inclusive = true, message = "Amount cannot be negative")
	private BigDecimal amount;

	@DecimalMin(value = "0.0", inclusive = true, message = "BalanceAmount cannot be negative")
	private BigDecimal balanceAmount;
	private String paymentType;
//	private String transactionParty;
	private String tarnsactionDescription;
//	private String bankName;
//	private String accountNo;
	private String voucherNo;
	private String referenceNo;
	private BigDecimal tds;

	@Column(name = "payment_mode_id")
	private long paymentModeId;

	// get cat
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "payment_mode_id", nullable = false, insertable = false, updatable = false)
	private PaymentModeEntity paymentMode;
	@Column(name = "customer_id")
	private Long customerId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customer_id", insertable = false, updatable = false)
	private ManageCustomerEntity customer;

	@Column(name = "status_id")
	private Long statusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "status_id", insertable = false, updatable = false)
	private StatusMaster status;

	@Column(name = "company_bank_account_id")
	private Long companyBankAccountId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "company_bank_account_id", insertable = false, updatable = false)
	private CompanyBankAccountsEntity companyBankAccount;

//	@JsonManagedReference
//	@OneToMany(mappedBy = "bankTransaction", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
//	private List<BankTransactionReferenceEntity> references;

//
//	private Long referenceId;
//	private String referenceType;

}
