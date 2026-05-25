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

import lombok.Getter;
import lombok.Setter;

//@Data
@Getter
@Setter
@Entity
public class MakePaymentEntity extends BaseEntity {

	@Id

	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long paymentId;

//	@Column(name = "expense_id")
//	private long expenseId;
//	@Column(nullable = false)

	private Long referenceId;

	@Column(nullable = false)
	private String paymentType;
	// get cat
//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "expense_id", insertable = false, updatable = false)
//	private ManageExpenseEntity expense;

	@Column(name = "header_id")
	private Long headerId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "header_id", insertable = false, updatable = false)
//	@JsonManagedReference
	private InvoiceHeaderEntity header;

	private LocalDate paymentDate;

	@DecimalMin(value = "0.0", inclusive = true, message = "Amount cannot be negative")
	private BigDecimal amount;

	@DecimalMin(value = "0.0", inclusive = true, message = "Tds cannot be negative")
	private BigDecimal tds;

	@DecimalMin(value = "0.0", inclusive = true, message = "Paid Amount cannot be negative")
	private BigDecimal paidAmount;

	@DecimalMin(value = "0.0", inclusive = true, message = "cumulativePaidAmount cannot be negative")
	private BigDecimal cumulativePaidAmount;

	@DecimalMin(value = "0.0", inclusive = true, message = "balanceAmount cannot be negative")
	private BigDecimal balanceAmount;
//	private BigDecimal netTotal;

	private String remark;
//	private String typeOfMakePayment;

	@Column(name = "payment_mode_id")
	private long paymentModeId;

	// get cat
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "payment_mode_id", nullable = false, insertable = false, updatable = false)
	private PaymentModeEntity paymentMode;
//	BankTransactionDetailsEntity
	@Column(name = "transaction_id")
	private Long transactionId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "transaction_id", insertable = false, updatable = false)
	private BankTransactionDetailsEntity bankTransaction;

//	@Column(name = "invoice_header_id")
//	private Long invoiceHeaderId;
//	
//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "invoice_header_id", nullable = false,   insertable = false, updatable = false)
//	private InvoiceHeaderEntity invoiceHeader;

}
