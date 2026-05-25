package com.rytways.model;

import java.time.LocalDate;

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
public class ChatBotEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private long commentId;

	private String comment;
	private String response;
	private LocalDate responseDate;
	private String commentTime;
	private String responseTime;
	private long commentBy;
	private long responseBy;

	private String referenceType;
	private Long referenceTypeId;

	private Long enquiryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "enquiryId", insertable = false, updatable = false)
	private BookEnquiryEntity enquiry;

}
