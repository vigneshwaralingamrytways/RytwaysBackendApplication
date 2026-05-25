package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonBackReference;

import lombok.Data;

@Entity
@Data
public class BankTransactionReferenceEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long mappingId;

//	private Long transactionId;

	private Long referenceId;

	private String referenceType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "transaction_id")
	@JsonBackReference
	private BankTransactionDetailsEntity bankTransaction;
}
