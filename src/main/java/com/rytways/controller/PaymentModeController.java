package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.PaymentModeEntity;
import com.rytways.service.PaymentModeService;

@RequestMapping("paymentMode")
@RestController
public class PaymentModeController {

	@Autowired
	PaymentModeService service;
	
	
	@GetMapping("/getall")
	public List<PaymentModeEntity> getall() {
		return service.getall();
	}
	
}
