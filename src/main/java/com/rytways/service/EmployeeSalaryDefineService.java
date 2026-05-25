package com.rytways.service;

import java.util.Base64;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.rytways.model.EmployeeRole;
import com.rytways.model.EmployeeSalaryDefineEntity;
import com.rytways.repository.EmployeeRoleRepo;
import com.rytways.repository.EmployeeSalaryDefineRepo;

@Service
public class EmployeeSalaryDefineService {

	@Autowired
	EmployeeSalaryDefineRepo repo;

	@Autowired
	EmployeeRoleRepo employeeRmleRepo;

	public List<EmployeeSalaryDefineEntity> getall() {
		List<EmployeeSalaryDefineEntity> list = repo.findAll();
		for (EmployeeSalaryDefineEntity entity : list) {
			if (entity.getComponentVal() != null) {
				try {
					byte[] decodedBytes = Base64.getDecoder().decode(entity.getComponentVal());
					entity.setComponentValue(Double.parseDouble(new String(decodedBytes)));
				} catch (Exception e) {
					entity.setComponentValue(0.0);
				}
			}
		}
		return list;
	}

	public EmployeeSalaryDefineEntity create(EmployeeSalaryDefineEntity salaryDefine) {

//		String hashedSalary = passwordEncoder.encode(e.getCurrentComponentValue().toString());
//		e.setEncodedSalary(hashedSalary);
//		String hashedCompVal = passwordEncoder.encode(salaryDefine.getComponentValue().toString());
//		salaryDefine.setComponentVal(hashedCompVal);
		if (salaryDefine.getComponentValue() != null) {
			String encoded = Base64.getEncoder().encodeToString(salaryDefine.getComponentValue().toString().getBytes());
			salaryDefine.setComponentVal(encoded);

		}
		Optional<EmployeeRole> emp = employeeRmleRepo.findById(salaryDefine.getRoleId());
		emp.get().setDefined(true);

		return repo.save(salaryDefine);
	}

	public EmployeeSalaryDefineEntity update(long id, EmployeeSalaryDefineEntity updatedDetails) {
		return repo.findById(id).map(existingEntity -> {
			existingEntity.setRoleId(updatedDetails.getRoleId());
			existingEntity.setComponentTypeId(updatedDetails.getComponentTypeId());
			existingEntity.setComponentName(updatedDetails.getComponentName());
			existingEntity.setComponentValue(updatedDetails.getComponentValue());
			if (updatedDetails.getComponentValue() != null) {
				String encoded = Base64.getEncoder()
						.encodeToString(updatedDetails.getComponentValue().toString().getBytes());
				existingEntity.setComponentVal(encoded);
			}
			return repo.save(existingEntity);
		}).orElseThrow(() -> new RuntimeException("Record not found with id " + id));
	}

	public void delete(long id) {

		Optional<EmployeeSalaryDefineEntity> salaryDefine = repo.findById(id);
		Optional<EmployeeRole> emp = employeeRmleRepo.findById(salaryDefine.get().getRoleId());
		emp.get().setDefined(false);

		repo.deleteById(id);
	}

}
