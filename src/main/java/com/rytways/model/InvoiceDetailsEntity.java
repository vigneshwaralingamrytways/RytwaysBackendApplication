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

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Entity
//@Getter
//@Setter
@Data
public class InvoiceDetailsEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long invoiceDetailsId;
	private String itemDescription;
	private Long quantity;
	private BigDecimal amount;
	private Double tax;
//	private String invoiceType;
//	private String sacCode;

	@Column(name = "sac_code_id")
	private Long sacCodeId;
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "sac_code_id", insertable = false, updatable = false)
	private SacCodeEntity sacCode;

	private BigDecimal netTotal;

	private String typeOfInvoiceDetails;

//	@OneToMany(mappedBy = "invoiceDetails", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
//	private List<PaymentDetailsEntity> paymentDetails;

//	@Column(name = "invoice_header_id")
	@Column(name = "invoice_header_id")
	private Long invoiceHeaderId;

	@ManyToOne(fetch = FetchType.EAGER)
//	@JsonBackReference
	@JsonIgnoreProperties("invoiceDetails")
	@JoinColumn(name = "invoice_header_id", insertable = false, updatable = false)
	private InvoiceHeaderEntity invoiceHeader;

//
//	@OneToMany(mappedBy = "invoiceDetails", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
////	@JsonManagedReference
//	private List<PaymentDetailsEntity> paymentDetails;

	@Column(name = "service_type_id")
	private Long serviceTypeId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "service_type_id", nullable = false, insertable = false, updatable = false)
	private ManageServiceTypeEntity manageServiceType;

//	only for sales(typeOfInvoiceDetails
	private BigDecimal buyingPrice;
//	selling priceing - amount
	private BigDecimal marginAmount;

}
