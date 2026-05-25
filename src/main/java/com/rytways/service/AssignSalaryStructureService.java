package com.rytways.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.rytways.model.AssignSalaryStructureEntity;
import com.rytways.model.EmployeeSalaryDefineEntity;
import com.rytways.model.ManageEmployeeEntity;
import com.rytways.repository.AssignSalaryStructureRepo;
import com.rytways.repository.EmployeeSalaryDefineRepo;
import com.rytways.repository.ManageEmployeeRepo;

@Service
public class AssignSalaryStructureService {
	@Autowired
	AssignSalaryStructureRepo repo;
	@Autowired
	ManageEmployeeRepo employeeRepo;
	@Autowired
	EmployeeSalaryDefineRepo salaryDefineRepo;

//	public List<AssignSalaryStructureEntity> getall() {
//		List<AssignSalaryStructureEntity> list = repo.findAll();
//		
//		for (AssignSalaryStructureEntity e : list) {
//			if (e.getEncodedCurrentComponentValue() != null) {
//				byte[] decodedBytes = Base64.getDecoder().decode(e.getEncodedCurrentComponentValue());
//				e.setCurrentComponentValue(Double.parseDouble(new String(decodedBytes)));
//			}
//			if (e.getEncodedHistoryComponentValue() != null) {
//				byte[] decodedBytes = Base64.getDecoder().decode(e.getEncodedHistoryComponentValue());
//				e.setHistoryComponentValue(Double.parseDouble(new String(decodedBytes)));
//			}
//		}
//
//		return list;
//	}
	public List<AssignSalaryStructureEntity> getall() {

		List<ManageEmployeeEntity> employees = employeeRepo.findAll();
		List<AssignSalaryStructureEntity> finalList = new ArrayList<>();

		for (ManageEmployeeEntity emp : employees) {
			if (emp.isAssignedSalary()) {
				// employee has assigned salary ? get from AssignSalaryStructureEntity
				List<AssignSalaryStructureEntity> assignedList = repo.findByEmployeeId(emp.getEmployeeId());

				for (AssignSalaryStructureEntity e : assignedList) {
					if (e.getEncodedCurrentComponentValue() != null) {
						byte[] decodedBytes = Base64.getDecoder().decode(e.getEncodedCurrentComponentValue());
						e.setCurrentComponentValue(Double.parseDouble(new String(decodedBytes)));
					}
//					if (e.getEncodedHistoryComponentValue() != null) {
//						byte[] decodedBytes = Base64.getDecoder().decode(e.getEncodedHistoryComponentValue());
//						e.setHistoryComponentValue(Double.parseDouble(new String(decodedBytes)));
//					}
					if (e.getSalaryDefine() != null && e.getSalaryDefine().getComponentVal() != null) {
						byte[] defDecoded = Base64.getDecoder().decode(e.getSalaryDefine().getComponentVal());
						e.getSalaryDefine().setComponentValue(Double.parseDouble(new String(defDecoded)));
					}
					finalList.addAll(assignedList);

				}

			} else {
				// employee not assigned ? get from EmployeeSalaryDefineEntity
				List<EmployeeSalaryDefineEntity> defs = salaryDefineRepo.findByRoleId(emp.getRoleId());

				for (EmployeeSalaryDefineEntity d : defs) {
					AssignSalaryStructureEntity a = new AssignSalaryStructureEntity();
					a.setSalaryDefineId(d.getSalaryDefineId());
					a.setSalaryDefine(d);
					a.setEmployeeId(emp.getEmployeeId());
					a.setCurrentComponentValue(d.getComponentValue());
					finalList.add(a);
				}
			}
		}

		return finalList;
	}

	public List<AssignSalaryStructureEntity> create(List<AssignSalaryStructureEntity> entities) {

		if (entities == null || entities.isEmpty()) {
			throw new RuntimeException("Salary data is empty");
		}
		BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

		Long employeeId = entities.get(0).getEmployeeId();

		ManageEmployeeEntity emp = employeeRepo.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found with id " + employeeId));

		if (emp.isAssignedSalary()) {
			throw new RuntimeException("Salary already assigned. Use Salary Update.");
		}

		emp.setAssignedSalary(true);

		LocalDate assignDate = entities.get(0).getSalaryDate();
		if (assignDate == null) {
//			throw new RuntimeException("Salary date is needed");
			assignDate = LocalDate.now();
		}

		for (AssignSalaryStructureEntity e : entities) {
//			e.setHistoryComponentValue(0.0);
//			e.setSalaryDate(null);
//			if (e.getCurrentComponentValue() != null) {
//				String hashedSalary = passwordEncoder.encode(e.getCurrentComponentValue().toString());
//				e.setEncodedCurrentComponentValue(hashedSalary);
//			}
//			if (e.getHistoryComponentValue() != null) {
//				String hashedHistory = passwordEncoder.encode(e.getHistoryComponentValue().toString());
//				e.setEncodedHistoryComponentValue(hashedHistory);
//			} else {
//				e.setEncodedHistoryComponentValue(passwordEncoder.encode("0.00"));
//			}
			if (e.getCurrentComponentValue() != null) {
				String encoded = Base64.getEncoder().encodeToString(e.getCurrentComponentValue().toString().getBytes());
				e.setEncodedCurrentComponentValue(encoded);
			}
			Double historyVal = (e.getHistoryComponentValue() != null) ? e.getHistoryComponentValue() : 0.0;
			String encodedHistory = Base64.getEncoder().encodeToString(historyVal.toString().getBytes());
			e.setEncodedHistoryComponentValue(encodedHistory);

			e.setSalaryDate(assignDate);

		}

		List<AssignSalaryStructureEntity> saved = repo.saveAll(entities);
		employeeRepo.save(emp);
		return saved;
	}

//	public AssignSalaryStructureEntity updateSalary(Long id, Double Newsalary,int year,int month) {
//
//		AssignSalaryStructureEntity sal = repo.findById(id)
//				.orElseThrow(() -> new RuntimeException("Assign Salary not found with id: " + id));
//
//		sal.setHistoryComponentValue(sal.getCurrentComponentValue() == null ? 0 : sal.getCurrentComponentValue());
//		sal.setCurrentComponentValue(Newsalary);
//
//		sal.setSalaryDate(LocalDate.of(year,month,1));
//		return repo.save(sal);
//	}

	public void delete(Long id) {

		AssignSalaryStructureEntity sal = repo.findById(id)
				.orElseThrow(() -> new RuntimeException("Assign Salary not found with id: " + id));

		repo.delete(sal);
	}

}
