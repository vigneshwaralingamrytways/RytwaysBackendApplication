package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.AttendenceTypeMasterEntity;
import com.rytways.repository.AttendenceTypeMasterRepo;

@Service
public class AttendenceTypeMasterService {

	
	@Autowired 
	AttendenceTypeMasterRepo repo;
	
	public List<AttendenceTypeMasterEntity> getall() {
		return repo.findAll();
	}
	
	
	
	public AttendenceTypeMasterEntity create(AttendenceTypeMasterEntity type) {
		return repo.save(type);
	}
	public void delete(long id) {
		repo.deleteById(id);
	}
	
}
