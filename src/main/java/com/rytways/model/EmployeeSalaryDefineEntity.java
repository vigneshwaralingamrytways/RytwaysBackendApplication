package com.rytways.model;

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

@Entity
@Data
public class EmployeeSalaryDefineEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long salaryDefineId;

	@Column(name = "role_id")
	private Long roleId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "role_id", insertable = false, updatable = false)
	private Roles role;

	@Column(name = "component_type_id")
	private Long componentTypeId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "component_type_id", insertable = false, updatable = false)
	private ComponentTypeMaster componentType;

	private String componentName;
	@Transient
	private Double componentValue;

	private String componentVal;

}
