package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Data
@Entity
public class ManageInvoiceTypeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long invoiceTypId;
	private String invoiceTypeName;
}
