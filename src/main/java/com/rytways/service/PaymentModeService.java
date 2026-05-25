package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.PaymentModeEntity;
import com.rytways.repository.PaymentModeRepo;

@Service

public class PaymentModeService {

	@Autowired
	PaymentModeRepo repo;

	public List<PaymentModeEntity> getall() {
		return repo.findAll();
	}

}
