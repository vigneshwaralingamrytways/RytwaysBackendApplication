package com.rytways.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.rytways.dto.LoadOptionsStringDto;
 
import com.rytways.model.Region;
 
import com.rytways.repository.RegionRepository;
 
import com.rytways.service.RegionMasterService;
 

@RestController
@RequestMapping("/regionMaster")
public class RegionMasterController {

	
	@Autowired
	private RegionRepository regtMasterRepo;
	
 
	
	private final RegionMasterService regMasterService;
	
	
	@Autowired
	public RegionMasterController (RegionMasterService regMasterService) {
		this.regMasterService = regMasterService;
	}

	
	@PostMapping("/create")
    public ResponseEntity<Region> createRegion(@RequestBody Region region){
	 
	 	 
	 	region = regMasterService.saveRegDetails(region);
       
        return new ResponseEntity<>(region,HttpStatus.OK);
    }
	
	
	
	@GetMapping("/regionMaster")
    public ResponseEntity <List<Region>> listRegions(){
	 
	 
	 
	 	List<Region> regions=regtMasterRepo.findAll();
	 	
	 	System.out.println("List<Region> regions=>>"+regions.size());
       
        return new ResponseEntity<>(regions,HttpStatus.OK);
    }
	

	@GetMapping("/loadOptions")
	    public ResponseEntity <List<LoadOptionsStringDto>> loadRegionsOptions(){
		 		 	
		 
		 	List<LoadOptionsStringDto> regions=regMasterService.loadRegionptions();
	       
	        return new ResponseEntity<>(regions,HttpStatus.OK);
	    }
	
		/*
		 * ("/listDiscounts") public ResponseEntity <List<DiscountMaster>>
		 * listDiscounts(@RequestBody DiscountMaster discount){
		 * 
		 * 
		 * List<DiscountMaster>
		 * discountList=discountMasterService.getDiscountList(discount.getRegionId());
		 * 
		 * return new ResponseEntity<>(discountList,HttpStatus.OK); }
		 */
	
	
//	@PostMapping("/getTerms")
//	public ResponseEntity<TermsMaster> getTermsByRegionId(@RequestBody TermsMaster termsMaster) {
//	    TermsMaster terms = termsService.getTermsByRegionId(termsMaster.getRegionId());
//	    if (terms == null) {
//	        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//	    }
//	    return new ResponseEntity<>(terms, HttpStatus.OK);
//	}

	
}