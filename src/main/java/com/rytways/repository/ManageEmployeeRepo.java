package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.DepartmentMaster;
import com.rytways.model.ManageEmployeeEntity;

@Repository
public interface ManageEmployeeRepo extends JpaRepository<ManageEmployeeEntity, Long> {

	DepartmentMaster findByDepartmentId(Integer departmentId);

	ManageEmployeeEntity findByOfficialEmailId(String offEmailId);

	ManageEmployeeEntity findByEmployeeName(String personName);

}
