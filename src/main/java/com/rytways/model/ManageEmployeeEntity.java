package com.rytways.model;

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
public class ManageEmployeeEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long employeeId;

	private String employeeName;
	private String employeeCode;

	@Column(name = "department_id")
	private Integer departmentId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "department_id", insertable = false, updatable = false)
	private DepartmentMaster department;

//	@Column(name = "emp_role_id")
//	private Long empRoleId;
//
//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "emp_role_id", insertable = false, updatable = false)
//	private EmployeeRole empRole;

	@Column(name = "role_id")
	private Long roleId;
//
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "role_id", insertable = false, updatable = false)
	private Roles role;

	private String gender;

	private String permanentAddress;
	private String currentAddress;

	private String city;

	@Column(name = "state_id")
	private long stateId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "state_id", insertable = false, updatable = false)
	private StateMasterEntity state;

	@Column(name = "country_id")
	private long countryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "country_id", insertable = false, updatable = false)
	private CountryNameMasterEntity country;

	private String panNo;
	private String aadhaarNo;
	private String bloodGroup;

	private String mobileNo;
	private String alternateContactNo;

	private String personalEmailId;
	private String officialEmailId;

	private String designation;
	private boolean isAssignedSalary;
	private String password;

}
