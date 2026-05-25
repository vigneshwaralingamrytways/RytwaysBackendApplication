package com.rytways.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.Data;

@Entity
@Data
public class CompanyMaster {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "company_id")
	private Long companyId;

	private String companyName;
	private String gstNo;
	private String panNo;
	private String companyAddress;
	private String imgLocation;
	private String phoneNo;
	private String emailId;
	private String city;
	@Column(name = "state_id")
	private Long stateId;

	@ManyToOne
	@JoinColumn(name = "state_id", insertable = false, updatable = false)
	private StateMasterEntity state;
}
