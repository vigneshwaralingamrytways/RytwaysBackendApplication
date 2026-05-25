package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.MarkAttendenceEntity;
import com.rytways.service.MarkAttendenceService;

@RestController
@RequestMapping("/markAttendence")
public class MarkAttendenceController {
@Autowired
MarkAttendenceService service;

	
	@GetMapping("/getall")
	public List<MarkAttendenceEntity> getall() {
		return service.getall();
	}
	
	@PostMapping("/create")
	public MarkAttendenceEntity cretae(@RequestBody MarkAttendenceEntity attendence) {
		return service.create(attendence);
	}
	
	@PostMapping("/update/{markAttendenceId}/{attendenceTypeId}")
	public MarkAttendenceEntity updateAttendence(@PathVariable long markAttendenceId, @PathVariable long attendenceTypeId ) {
		return service.update(markAttendenceId, attendenceTypeId);
	}
//	
	
	
}
