package com.rytways.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.validation.constraints.DecimalMin;

import lombok.Data;

@Entity
@Data
public class ManageExpenseEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long expenseId;

	private LocalDate expenseDate;

	private String expenseDesc;

	@Column(name = "expense_catagory_id")
	private Long expenseCatagoryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "expense_catagory_id", insertable = false, updatable = false)
	private ExpenseCatagoryEntity expenseCatagory;

	@Column(name = "expense_sub_catagory_id")
	private Long expenseSubCatagoryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "expense_sub_catagory_id", insertable = false, updatable = false)
	private ExpenseSubCatagoryEntity expenseSubCatagory;

	@DecimalMin(value = "0.0", inclusive = true, message = "Amount cannot be negative")
	private BigDecimal amount;

	@DecimalMin(value = "0.0", inclusive = true, message = "PaidAmount cannot be negative")
	private BigDecimal paid;

	@DecimalMin(value = "0.0", inclusive = true, message = "Balance cannot be negative")
	private BigDecimal balance;

	@Column(name = "statusId")
	Long statusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "statusId", insertable = false, updatable = false)
	StatusMaster status;

//	    @ManyToOne(fetch = FetchType.EAGER)
//	    @JoinColumn(name = "payment_id", insertable = false, updatable = false)
//	    private List<MakePaymentEntity> paymentList;
//	    private MakePaymentEntity makePaymentEntity;
//	    
//	    
//	    @Column(name="payment_id")
//	    private Long paymentId;

//	    @Column(name = "payment_id")
//	    private Long paymentId;

//	    @OneToMany(fetch = FetchType.EAGER)
//	    @JoinColumn(name = "payment_id", insertable = false, updatable = false)
//	    private List<MakePaymentEntity> makePaymentEntity;
}
