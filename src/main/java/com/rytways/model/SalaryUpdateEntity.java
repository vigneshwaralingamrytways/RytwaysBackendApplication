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
import javax.persistence.Transient;

import lombok.Data;

@Data
@Entity

public class SalaryUpdateEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long salaryUpdateId;

	@Column(name = "salary_assign_id")
	private Long salaryAssignId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "salary_assign_id", insertable = false, updatable = false)
	private AssignSalaryStructureEntity salaryAssign;

	private LocalDate date;
	@Transient
	private Double historyComponentValue;
	@Transient
	private Double currentComponentValue;

	private String encodedCurrentComponentValue;

	private String encodedHistoryComponentValue;
}
