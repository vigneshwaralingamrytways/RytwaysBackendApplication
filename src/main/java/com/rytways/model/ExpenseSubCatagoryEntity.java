package com.rytways.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.Data;

@Entity
@Data
public class ExpenseSubCatagoryEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	long expenseSubCatagoryId;
	long seqNo;
	String expenseSubCatagory;
	String expSubCatagoryDesc;
	
	
	//edit .delet.add expcata
	@Column(name = "expense_catagory_id")
	 long expenseCatagoryId;

	//get cat
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "expense_catagory_id", insertable = false, updatable = false)
	 ExpenseCatagoryEntity expenseCatagory;
	
	
	
	@Column(name = "statusId")
    long statusId;
	
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "statusId", nullable = false, insertable = false, updatable = false)
     StatusMaster status;

}
