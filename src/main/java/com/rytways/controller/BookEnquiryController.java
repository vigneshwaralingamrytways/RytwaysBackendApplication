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

import com.rytways.model.BookEnquiryEntity;
import com.rytways.service.BookEnquiryService;

@RestController
@RequestMapping("/bookEnquiry")
public class BookEnquiryController {

	@Autowired
	BookEnquiryService bookEnquiryService;

	@GetMapping("/getall")
	public ResponseEntity<List<BookEnquiryEntity>> getAll() {
		List<BookEnquiryEntity> list = bookEnquiryService.getAllEnquiries();
		return new ResponseEntity<>(list, HttpStatus.OK);
	}
	 @PostMapping("/create")
	    public ResponseEntity<BookEnquiryEntity> create(
	            @RequestBody BookEnquiryEntity enquiry) {
	        return new ResponseEntity<>(
	        		bookEnquiryService.createEnquiry(enquiry),
	                HttpStatus.OK
	        );
	   
	}
	@GetMapping("/getone/{id}")
	public ResponseEntity<BookEnquiryEntity> getOne(@PathVariable long id) {
		BookEnquiryEntity enquiry = bookEnquiryService.getEnquiryById(id);
		return new ResponseEntity<>(enquiry, HttpStatus.OK);
	}

	@PostMapping("/update/{id}")
	public ResponseEntity<BookEnquiryEntity> update(@PathVariable long id, @RequestBody BookEnquiryEntity enquiry) {

		BookEnquiryEntity updated = bookEnquiryService.updateEnquiryById(enquiry, id);

		return new ResponseEntity<>(updated, HttpStatus.OK);
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<String> deleteOne(@PathVariable long id) {
		try {
			bookEnquiryService.deleteEnquiryById(id);
			return new ResponseEntity<>("Enquiry deleted with id : " + id, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
		}
	}

}
