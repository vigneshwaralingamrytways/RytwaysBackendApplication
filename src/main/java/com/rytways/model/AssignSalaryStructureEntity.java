package com.rytways.model;

import javax.persistence.Transient;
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
public class AssignSalaryStructureEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long salaryAssignId;

	@Column(name = "employee_id")
	private Long employeeId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "employee_id", insertable = false, updatable = false)
	private ManageEmployeeEntity employee;

	@Column(name = "salary_define_id")
	private Long salaryDefineId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "salary_define_id", insertable = false, updatable = false)
	private EmployeeSalaryDefineEntity salaryDefine;

	@Transient
	private Double currentComponentValue;

	@Transient
	private Double historyComponentValue;

	private LocalDate salaryDate;

	private String encodedCurrentComponentValue;

	private String encodedHistoryComponentValue;

}
