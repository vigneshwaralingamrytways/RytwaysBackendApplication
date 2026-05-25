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

//import lombok.Data;2

@Data
@Entity
public class MarkAttendenceEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long markAttendanceId;

//	@Column(name = "employee_id")
//	private long employeeId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "employee_id")
	private ManageEmployeeEntity employee;

//	@Column(name = "department_id")
//	private long departmentId;

//	@ManyToOne(fetch = FetchType.EAGER)
//	@JoinColumn(name = "department_id")
//	private DepartmentMaster department;

//	@Column(name = "attendance_type_id")
//	private long attendenceTypeId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "attendance_type_id")
	private AttendenceTypeMasterEntity attendanceType;

	private LocalDate markAttendanceDate;

}
