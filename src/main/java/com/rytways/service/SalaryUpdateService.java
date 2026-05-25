package com.rytways.service;

import java.time.LocalDate;
import java.util.Base64;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.rytways.model.AssignSalaryStructureEntity;
import com.rytways.model.SalaryUpdateEntity;
import com.rytways.repository.AssignSalaryStructureRepo;
import com.rytways.repository.SalaryUpdateRepo;

@Service
public class SalaryUpdateService {
	@Autowired
	private SalaryUpdateRepo salaryUpdateRepo;

	@Autowired
	private AssignSalaryStructureRepo assignSalaryRepo;

	public List<SalaryUpdateEntity> getall() {
		List<SalaryUpdateEntity> list = salaryUpdateRepo.findAll();
		for (SalaryUpdateEntity entity : list) {
			decodeValues(entity);
		}
		return list;
	}

	public List<SalaryUpdateEntity> getByEmployee(Long employeeId) {
		List<SalaryUpdateEntity> list = salaryUpdateRepo.findBySalaryAssign_EmployeeId(employeeId);
		for (SalaryUpdateEntity entity : list) {
			decodeValues(entity);
		}
		return list;
	}

	public List<SalaryUpdateEntity> getmonthWiseSalaryUpdate(Long employeeId, LocalDate month) {
		LocalDate day = month.withDayOfMonth(1);
		List<SalaryUpdateEntity> list = salaryUpdateRepo.findBySalaryAssign_EmployeeIdAndDate(employeeId, day);
		for (SalaryUpdateEntity entity : list) {
			decodeValues(entity);
		}
		return list;
	}

//	public SalaryUpdateEntity updateSalary(
//
//			Long salaryAssignId, Double newValue, int year, int month) {
//
//		LocalDate firstDay = LocalDate.of(year, month, 1);
//
//		AssignSalaryStructureEntity assign = assignSalaryRepo.findById(salaryAssignId)
//				.orElseThrow(() -> new RuntimeException("Assign salary not found"));
//
//		SalaryUpdateEntity update = salaryUpdateRepo.findBySalaryAssignIdAndMonth(salaryAssignId, firstDay);
//		Double historyValue = (assign.getCurrentComponentValue() != null) ? assign.getCurrentComponentValue() : 0.0;
//
//		if (update != null) {
////			update.setHistoryComponentValue(update.getCurrentComponentValue());
//			update.setCurrentComponentValue(newValue);
//		} else {
//			update = new SalaryUpdateEntity();
//			update.setEmployeeId(assign.getEmployeeId());
//			update.setSalaryAssignId(salaryAssignId);
//			update.setMonth(firstDay);
//			update.setHistoryComponentValue(historyValue);
//			update.setCurrentComponentValue(newValue);
//		}
//		return salaryUpdateRepo.save(update);
//
////		SalaryUpdateEntity update = salaryUpdateRepo.findById(salaryUpdateId)
////				.orElseThrow(() -> new RuntimeException("Salary update id  not found"));
////
//////	        LocalDate firstDay = month.withDayOfMonth(1);
////		update.setHistoryComponentValue(update.getCurrentComponentValue());
////		update.setCurrentComponentValue(newValue);
//
////	        SalaryUpdateEntity salaryUpdate =
////	                salaryUpdateRepo.findBySalaryAssignIdAndMonth(
////	                        salaryAssignId, firstDay);
//
////	        if (update != null) {
////
////	            update.setHistoryComponentValue(update.getCurrentComponentValue());
////	            update.setCurrentComponentValue(newValue);
////
////	        }
//
////	        assignSalaryRepo.save(assign);
//
////	        return update;
//	}
//
	public SalaryUpdateEntity create(Long assignId, Double newvalue, LocalDate date) {
		AssignSalaryStructureEntity assign = assignSalaryRepo.findById(assignId)
				.orElseThrow(() -> new RuntimeException("Assign salary not found"));

		SalaryUpdateEntity existing = salaryUpdateRepo.findBySalaryAssignIdAndDate(assignId, date);

		Double historyValue = (assign.getCurrentComponentValue() != null) ? assign.getCurrentComponentValue() : 0.0;

		if (existing != null) {
//			throw new RuntimeException("Salary update already exists for this date. Please use Update.");
			existing.setCurrentComponentValue(newvalue);
			existing.setEncodedCurrentComponentValue(encode(newvalue.toString()));
		} else {
			existing = new SalaryUpdateEntity();
			existing.setSalaryAssignId(assignId);
			existing.setDate(date);
			existing.setCurrentComponentValue(newvalue);
			existing.setEncodedCurrentComponentValue(encode(newvalue.toString()));
			Double historyVal = (assign.getCurrentComponentValue() != null) ? assign.getCurrentComponentValue() : 0.0;
			existing.setHistoryComponentValue(historyVal);
			existing.setEncodedHistoryComponentValue(encode(historyVal.toString()));
		}
		return salaryUpdateRepo.save(existing);

	}

	private String encode(String value) {
		return Base64.getEncoder().encodeToString(value.getBytes());
	}

	private void decodeValues(SalaryUpdateEntity entity) {
		try {
			if (entity.getEncodedCurrentComponentValue() != null) {
				byte[] decoded = Base64.getDecoder().decode(entity.getEncodedCurrentComponentValue());
				entity.setCurrentComponentValue(Double.parseDouble(new String(decoded)));
			}
			if (entity.getEncodedHistoryComponentValue() != null) {
				byte[] decoded = Base64.getDecoder().decode(entity.getEncodedHistoryComponentValue());
				entity.setHistoryComponentValue(Double.parseDouble(new String(decoded)));
			}
		} catch (Exception e) {

			entity.setCurrentComponentValue(0.0);
			entity.setHistoryComponentValue(0.0);

		}
	}
}
