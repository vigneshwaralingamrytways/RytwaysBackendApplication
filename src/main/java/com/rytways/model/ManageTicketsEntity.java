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
import javax.persistence.OneToOne;

import lombok.Data;

@Data
@Entity
public class ManageTicketsEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long manageTicketId;

	@Column(name = "ticket_id")
	private Long ticketId;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "ticket_id", insertable = false, updatable = false)
	private BookTicketsEntity ticket;

	@Column(name = "employee_id")
	private Long employeeId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "employee_id", insertable = false, updatable = false)
	private ManageEmployeeEntity employee;

	LocalDate assignedOn;
	LocalDate completedDate;
	String totalTimeSpent;
	String response;

	@Column(name = "status_id")
	private Long statusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "status_id", insertable = false, updatable = false)
	private StatusMaster status;

}
