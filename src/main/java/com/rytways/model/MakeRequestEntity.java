package com.rytways.model;

import java.time.LocalDate;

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
public class MakeRequestEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long requestId;

	private LocalDate requestDate;

	private String requestType;

	private LocalDate fromDate;

	private LocalDate toDate;

	private String purpuse;
	private String requestDesc;

	private String toPerson;
	@Column(name = "user_id")
	private Long userId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "user_id", insertable = false, updatable = false)
	private Users users;

	@ManyToOne
	@JoinColumn(name = "status_id")
	private StatusMaster status;
	private String approveRemarks;
}
