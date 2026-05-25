package com.rytways.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.Data;

@Data
@Entity

public class BookTicketsActivityLogsEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long ticketsActivityLogsId;

	private LocalDateTime startTime;
	private LocalDateTime endTime;
	private String durationHours;

	@Column(name = "ticket_id")
	private Long ticketId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "ticket_id", nullable = false, insertable = false, updatable = false)
	private BookTicketsEntity ticket;

}
