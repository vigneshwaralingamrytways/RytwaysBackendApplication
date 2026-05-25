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
import com.rytways.service.CurrencyMasterService;

@RestController
@RequestMapping("/currency")
public class CurrencyMasterController {

	@Autowired
	CurrencyMasterService cms;

	@PostMapping("/create")

	public ResponseEntity<CurrencyMasterEntity> create(@RequestBody CurrencyMasterEntity cme) {

		CurrencyMasterEntity newcme = cms.createCurency(cme);

		return new ResponseEntity<>(newcme, HttpStatus.OK);

	}

	// gettal

	@GetMapping("/getall")
	public ResponseEntity<List<CurrencyMasterEntity>> getaalcurency() {

		List<CurrencyMasterEntity> curency = cms.getallcurrency();

		return new ResponseEntity<>(curency, HttpStatus.OK);
	}

	// getonecurency
	@GetMapping("/get/{id}")
	public ResponseEntity<?> getonecurency(@PathVariable long id) {

		try {
			CurrencyMasterEntity curency = cms.getonecurency(id);
			return new ResponseEntity<>(curency, HttpStatus.OK);

		} catch (Exception e) {
			return new ResponseEntity<>(" curency not found with this id:" + id, HttpStatus.NOT_FOUND);
		}

	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<?> deleteonecurency(@PathVariable long id) {

		try {
			cms.delete(id);
			return new ResponseEntity<>("curency deleted with this id : "+id, HttpStatus.OK);

		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
		}

	}

	@DeleteMapping("/deleteall")
	public ResponseEntity<String> deleteall() {
		cms.deleteall();
		return new ResponseEntity<>("all curency is deleted", HttpStatus.OK);
	}

	@PostMapping("/update/{id}")
	public ResponseEntity<CurrencyMasterEntity> update(@RequestBody CurrencyMasterEntity cme, @PathVariable long id) {

		CurrencyMasterEntity cmupdated = cms.update(id, cme);

		return new ResponseEntity<>(cmupdated, HttpStatus.OK);

	}
	
	@PostMapping("/searchCurrency")
	public ResponseEntity<List<CurrencyMasterEntity>> searchCurrency(
	        @RequestBody CurrencyMasterEntity currency) {

	    List<CurrencyMasterEntity> list = cms.searchCurrency(currency);
	    return new ResponseEntity<>(list, HttpStatus.OK);
	}

	

}
