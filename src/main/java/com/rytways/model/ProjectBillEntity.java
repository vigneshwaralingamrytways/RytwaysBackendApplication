package com.rytways.model;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;

import lombok.Data;

@Data
@Entity
public class ProjectBillEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long billId;
	private BigDecimal utilizedAmount;

	@Column(name = "project_id")
	private Long projectId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "project_id", nullable = false, insertable = false, updatable = false)
	private ManageProject project;

//	@OneToMany(mappedBy = "projectBill", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
//	private List<InvoiceHeaderEntity> invoiceHeaders;
	@Column(name = "invoice_header_id")
	private Long invoiceHeaderId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "invoice_header_id", nullable = false, insertable = false, updatable = false)
	private InvoiceHeaderEntity invoiceHeaderEntity;

}
