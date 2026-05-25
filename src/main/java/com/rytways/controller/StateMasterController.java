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

import com.rytways.model.CurrencyMasterEntity;
import com.rytways.model.StateMasterEntity;
import com.rytways.service.StateMasterService;

@RestController
@RequestMapping("/state/")
public class StateMasterController {
@Autowired
StateMasterService sms;
	
	@GetMapping("getall")
	public ResponseEntity<List<StateMasterEntity>>  getAllState() {
		
		List<StateMasterEntity > allstate= sms.getallStatename();
		
		return new ResponseEntity<>(allstate,HttpStatus.OK);
	}
	
	@GetMapping("getone/{id}")
	public ResponseEntity<StateMasterEntity> getonestate(@PathVariable long id) {
		StateMasterEntity state=sms.getonesatename(id);
		return new ResponseEntity<>(state,HttpStatus.OK);
	}
	
	
	//create
	@PostMapping("create")
	public ResponseEntity<StateMasterEntity> creatState(@RequestBody StateMasterEntity state) {
		
//		sms.cretaState(state);
		return new ResponseEntity<>(sms.cretaState(state),HttpStatus.OK);
	}
	
	@DeleteMapping("deleteall")
	public ResponseEntity<String> deleteall() {
		sms.deleteAllState();
		return new ResponseEntity<>("all State is deleted", HttpStatus.OK);
	}
	
	@PostMapping("update/{id}")
	public ResponseEntity<StateMasterEntity> update(@RequestBody StateMasterEntity sme, @PathVariable long id) {

		StateMasterEntity updatedState = sms.upodatebyID(id, sme);

		return new ResponseEntity<>(updatedState, HttpStatus.OK);

	}
	
	@DeleteMapping("deleteone/{id}")
	public ResponseEntity<?> deleteonecurency(@PathVariable long id) {

		try {
			sms.deleteoneStateName(id);
			return new ResponseEntity<>("state deleted with this id : "+id, HttpStatus.OK);

		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
		}

	}
	
	@PostMapping("searchState")
	public ResponseEntity<List<StateMasterEntity>> searchState(
	        @RequestBody StateMasterEntity state) {

	    List<StateMasterEntity> list = sms.searchStates(state);
	    return new ResponseEntity<>(list, HttpStatus.OK);
	}

	
}
