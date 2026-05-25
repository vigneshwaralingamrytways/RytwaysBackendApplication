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

import com.rytways.model.CountryNameMasterEntity;
import com.rytways.service.CountryNameMasterService;

@RestController
@RequestMapping("/country")
public class CountryNameMasterController {
@Autowired
CountryNameMasterService cnms;
	
	@GetMapping("/getall")
	public ResponseEntity<List<CountryNameMasterEntity>>  getAllState() {
		
		List<CountryNameMasterEntity > allcountry= cnms.getallCountryName();
		
		return new ResponseEntity<>(allcountry,HttpStatus.OK);
	}
	
	@GetMapping("/getone/{id}")
	public ResponseEntity<CountryNameMasterEntity> getonestate(@PathVariable long id) {
		CountryNameMasterEntity country=cnms.getOneCountryName(id);
		return new ResponseEntity<>(country,HttpStatus.OK);
	}
	
	
	//create
	@PostMapping("/create")
	public ResponseEntity<CountryNameMasterEntity> creatState(@RequestBody CountryNameMasterEntity country) {
		
//		sms.cretaState(state);
		return new ResponseEntity<>(cnms.createCountry(country),HttpStatus.OK);
	}
	
	@DeleteMapping("/deleteall")
	public ResponseEntity<String> deleteall() {
		cnms.deleteallCountryName();
		return new ResponseEntity<>("all country is deleted", HttpStatus.OK);
	}
	
	@PostMapping("/update/{id}")
	public ResponseEntity<CountryNameMasterEntity> update( @PathVariable long id,@RequestBody CountryNameMasterEntity country) {

		CountryNameMasterEntity updatecountry = cnms.updatCountryNameById(country, id);

		return new ResponseEntity<>(updatecountry, HttpStatus.OK);

	}
	
	@DeleteMapping("/deleteone/{id}")
	public ResponseEntity<?> deleteonecurency(@PathVariable long id) {

		try {
			cnms.deletecountryById(id);
			return new ResponseEntity<>("country deleted with this id : "+id, HttpStatus.OK);

		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
		}

	}
	
	
	@PostMapping("/searchcountry")
	public ResponseEntity<List<CountryNameMasterEntity>> searchCountry(
	        @RequestBody CountryNameMasterEntity country) {

	    List<CountryNameMasterEntity> list = cnms.searchCountry(country);
	    return new ResponseEntity<>(list, HttpStatus.OK);
	}

	
}
