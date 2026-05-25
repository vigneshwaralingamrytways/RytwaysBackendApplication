package com.rytways.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.AttendenceTypeMasterEntity;
import com.rytways.model.MarkAttendenceEntity;
import com.rytways.repository.AttendenceTypeMasterRepo;
import com.rytways.repository.MarkAttendenceRepo;

@Service
public class MarkAttendenceService {

	@Autowired
	MarkAttendenceRepo repo;
	@Autowired
	private AttendenceTypeMasterRepo attendenceTypeRepo;

	public List<MarkAttendenceEntity> getall() {
		return repo.findAll();
	}

	public MarkAttendenceEntity create(MarkAttendenceEntity attendence) {
	 
		Optional<MarkAttendenceEntity> existing = repo.findByEmployeeEmployeeIdAndMarkAttendanceDate(
		        attendence.getEmployee().getEmployeeId(),
		        attendence.getMarkAttendanceDate()
		    );
		  if (existing.isPresent()) {
		        return existing.get();
		  }
		long typeId=attendence.getAttendanceType().getAttendenceTypeId();
		AttendenceTypeMasterEntity existingType=attendenceTypeRepo.findById(typeId)
        .orElseThrow(() -> new RuntimeException("Attendance Type not found"));
		
		attendence.setAttendanceType(existingType);
		return repo.save(attendence);
	}

	public MarkAttendenceEntity update(long markAttendenceId, long attendencetypeId) {

	    MarkAttendenceEntity oldAttendence = repo.findById(markAttendenceId)
	        .orElseThrow(() -> new RuntimeException(
	            "cant find the attendance with this id :" + markAttendenceId));

	    AttendenceTypeMasterEntity type =
	        attendenceTypeRepo.findById(attendencetypeId)
	        .orElseThrow(() -> new RuntimeException("Attendance Type not found"));

	    oldAttendence.setAttendanceType(type);

	    return repo.save(oldAttendence);
	}


}
