package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.EmployeeRole;
import com.rytways.model.Roles;
import com.rytways.repository.EmployeeRoleRepo;
import com.rytways.repository.RoleRepository;
import com.rytways.specifications.EmployeeRoleSpec;

@Service
public class EmployeeRoleService {

	@Autowired
	EmployeeRoleRepo employeeRmleRepo;
	@Autowired
	private RoleRepository roleRepository;

	public List<Roles> getall() {

		return roleRepository.findAll();
	}

	public Roles create(Roles role) {
		return roleRepository.save(role);
	}

	public void delete(long id) {
		roleRepository.deleteById(id);
	}

	public List<EmployeeRole> searchEmployeeRole(EmployeeRole filter) {

		Specification<EmployeeRole> spec = Specification.where(EmployeeRoleSpec.roleNameLike(filter.getEmpRoleName()));

		return employeeRmleRepo.findAll(spec);
	}

}
