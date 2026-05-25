package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.StateMasterEntity;
import com.rytways.model.StatusMaster;
import com.rytways.service.StatusMasterService;
@RestController
@RequestMapping("/status")
public class StatusMasterController {

	
	@Autowired 
	StatusMasterService statusmasterService;
	
	@PostMapping("/create")
	
	public ResponseEntity<StatusMaster> create(@RequestBody StatusMaster status) {
		
		return new ResponseEntity<>(statusmasterService.create(status),HttpStatus.OK);
	}
	
	
	@GetMapping("/getall")
	public ResponseEntity<List<StatusMaster>> getall() {
		return new ResponseEntity<>(statusmasterService.getall(),HttpStatus.OK);
	}
	
	@GetMapping("/getAllByStatusType/{StatusType}")
	public List<StatusMaster> getAllByStatusStype(@PathVariable String StatusType) {
		return statusmasterService.getByStatusType(StatusType);
	}
	
	@DeleteMapping("/delete/{id}")	
	public void delete(@PathVariable long id) {
		statusmasterService.delete(id);
	}

	@PostMapping("searchStatus")
	public ResponseEntity<List<StatusMaster>> searchStatus(
	        @RequestBody StatusMaster status) {

	    List<StatusMaster> list = statusmasterService.searchStatus(status);
	    return new ResponseEntity<>(list, HttpStatus.OK);
	}
	
	@PostMapping("update/{id}")
	public ResponseEntity<StatusMaster> update(@RequestBody StatusMaster status, @PathVariable long id) {

		StatusMaster updatedStatus = statusmasterService.upodatebyID(id, status);

		return new ResponseEntity<>(updatedStatus, HttpStatus.OK);

	}
	
}
