package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.SalaryUpdateEntity;

@Repository
public interface SalaryUpdateRepo extends JpaRepository<SalaryUpdateEntity, Long> {

	List<SalaryUpdateEntity> findBySalaryAssign_EmployeeId(Long employeeId);

//	SalaryUpdateEntity findBySalaryAssignIdAndMonth(Long salaryAssignId, LocalDate firstDay);

	SalaryUpdateEntity findBySalaryAssignIdAndDate(Long salaryAssignId, LocalDate date);
	List<SalaryUpdateEntity> findBySalaryAssign_EmployeeIdAndDate(Long employeeId, LocalDate date);
}
