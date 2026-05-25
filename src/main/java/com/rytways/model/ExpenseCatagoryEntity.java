package com.rytways.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseCatagoryEntity {

	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	long expenseCatagoryId;
	long seqNo;
	String expenseCatagory;
	String expCatagoryDesc;
	
	@Column(name = "statusId")
    long statusId;
	
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "statusId", nullable = false, insertable = false, updatable = false)
     StatusMaster status;
	
}
