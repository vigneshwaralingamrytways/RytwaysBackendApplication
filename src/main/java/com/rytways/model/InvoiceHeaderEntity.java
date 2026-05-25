package com.rytways.model;

import java.time.LocalDate;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Entity
//@Data
@Getter
@Setter
public class InvoiceHeaderEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long invoiceHeaderId;
	private String invoiceNo;
	private String invoiceTypeName;

	@Column(name = "supplier_id")
	private Long supplierId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "supplier_id", insertable = false, updatable = false)
//	@JsonManagedReference
	private ManageSupplierEntity supplier;
	@Column(name = "customer_id")
	private Long customerId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customer_id", insertable = false, updatable = false)
	private ManageCustomerEntity customer;

	private LocalDate invoiceDate;
	private String poNo;
	private LocalDate poDate;
	private String termOfDelivery;
	private String typeOfInvoiceHeader;

//	@OneToMany(mappedBy = "invoiceHeader", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
//	@JsonManagedReference
//	@JsonIgnoreProperties("invoiceHeader")
//	private List<InvoiceDetailsEntity> invoiceDetails;

	@OneToMany(mappedBy = "invoiceHeader", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@JsonIgnoreProperties("invoiceHeader")

	private List<InvoiceDetailsEntity> invoiceDetails;

	@OneToOne(mappedBy = "invoiceHeader", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@JsonIgnoreProperties("invoiceHeader")
	private PaymentDetailsEntity paymentDetails;

	@Column(name = "statusId")
	long statusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "statusId", insertable = false, updatable = false)
	StatusMaster status;

	 
 
//
}
