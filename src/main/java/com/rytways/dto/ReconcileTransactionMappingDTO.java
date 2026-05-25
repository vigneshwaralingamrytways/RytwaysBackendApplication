package com.rytways.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

@Data
public class ReconcileTransactionMappingDTO {

	private Long transactionId;
	private String invoiceNo;
	private String referenceType; // SALES, PURCHASE, EXPENSE
	private BigDecimal amountUtilized;
	private LocalDate mappedDate;
}
