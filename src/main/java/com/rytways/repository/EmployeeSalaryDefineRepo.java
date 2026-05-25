package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.EmployeeSalaryDefineEntity;

@Repository
public interface EmployeeSalaryDefineRepo extends JpaRepository<EmployeeSalaryDefineEntity, Long> {
//	List<EmployeeSalaryDefineEntity> findByEmpRoleId(Long empRoleId);
//
//	List<EmployeeSalaryDefineEntity> findByEmpRoleId(Long empRoleId);

	List<EmployeeSalaryDefineEntity> findByRoleId(Long roleId);

}
