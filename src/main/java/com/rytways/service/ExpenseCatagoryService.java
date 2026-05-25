package com.rytways.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.rytways.model.ExpenseCatagoryEntity;
import com.rytways.repository.ExpenseCatagoryRepo;

@Service
public class ExpenseCatagoryService {

	@Autowired
	ExpenseCatagoryRepo ecr;

	// getall

	public List<ExpenseCatagoryEntity> getallExpenseCatogory() {
		return ecr.findAll();
	}

//create
	public ExpenseCatagoryEntity create(ExpenseCatagoryEntity expcat) {
		return ecr.save(expcat);
		
	}



	// delete
	public void delete(long id) {
		ecr.deleteById(id);
	}

	
	
	
	
	
}
