package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.EmployeeRole;

@Repository
public interface EmployeeRoleRepo extends JpaRepository<EmployeeRole,Long> {

	List<EmployeeRole> findAll(Specification<EmployeeRole> spec);

}
