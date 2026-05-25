package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.AttendenceTypeMasterEntity;
import com.rytways.service.AttendenceTypeMasterService;

@RestController
@RequestMapping("/attendenceType")
public class AttendenceTypemasterController {

	
	
	@Autowired 
	AttendenceTypeMasterService service;
	
	
	@DeleteMapping("delete/{id}")
	public void delete(@PathVariable long id) {
		service.delete(id);
	}
	@GetMapping("/getall")
	public List<AttendenceTypeMasterEntity> getall() {
		return service.getall();
	}
	
	
	@PostMapping("/create")
	
	public AttendenceTypeMasterEntity cretae(@RequestBody AttendenceTypeMasterEntity type) {
		return  service.create(type);
	}
	
	
	
	
	
	
	
	
}
