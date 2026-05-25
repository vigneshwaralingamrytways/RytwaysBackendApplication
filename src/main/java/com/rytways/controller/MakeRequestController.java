package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.MakeRequestEntity;
import com.rytways.model.StatusMaster;
import com.rytways.service.MakeRequetService;

@RequestMapping("/makeRequest")
@RestController
public class MakeRequestController {

	@Autowired
	MakeRequetService service;

	@GetMapping("/getall")
	public List<MakeRequestEntity> getAllRequests() {
		return service.getall();
	}

	@GetMapping("/getByUserName/{userId}")
	public List<MakeRequestEntity> getByUserName(@PathVariable int userId) {
		return service.ReqForEmp(userId);

	}

	@PostMapping("/create")
	public MakeRequestEntity createRequest(@RequestBody MakeRequestEntity request) {
		return service.create(request);
	}

	@PostMapping("/update/{id}")
	public MakeRequestEntity updateRequest(@PathVariable long id, @RequestBody MakeRequestEntity request) {

		return service.update(id, request);
	}

	@DeleteMapping("/delete/{id}")
	public void delete(@PathVariable long id) {
		service.delete(id);
	}

	@GetMapping("/pending")
	public List<MakeRequestEntity> getPendingRequests() {
		return service.getPendingRequests();
	}

	@PutMapping("/updateStatus/{id}")
	public MakeRequestEntity updateStatus(@PathVariable long id, @RequestParam String status,
			@RequestParam String approveRemarks) {
		return service.updateStatus(id, status, approveRemarks);
	}

	@GetMapping("/statuses")
	public List<StatusMaster> getallStatuses() {
		return service.loadStatus();
	}
}
