package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.AssignSalaryStructureEntity;

@Repository
public interface AssignSalaryStructureRepo extends JpaRepository<AssignSalaryStructureEntity, Long> {

	boolean existsByEmployeeIdAndSalaryDefineId(Long employeeId, Long salaryDefineId);

	List<AssignSalaryStructureEntity> findByEmployee_EmployeeId(Long employeeId);

	List<AssignSalaryStructureEntity> findByEmployeeId(Long employeeId);

}
