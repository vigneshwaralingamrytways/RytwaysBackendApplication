package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ExpenseCatagoryEntity;
import com.rytways.model.ExpenseSubCatagoryEntity;
import com.rytways.repository.ExpenseSubCatagoryRepo;

@Service
public class ExpenseSubCatagoryService {

	@Autowired
	ExpenseSubCatagoryRepo ecr;

	// getall

	public List<ExpenseSubCatagoryEntity> getallExpenseCatogory() {
		return ecr.findAll();
	}
	
	//create
	public ExpenseSubCatagoryEntity create(ExpenseSubCatagoryEntity expsubcat) {
		
		
		return ecr.save(expsubcat);
	}
	
	
	
//
//	// getbyid single
//	public ExpenseSubCatagoryEntity getoneExpenseCatogory(long id) {
//		return ecr.findById(id).orElseThrow(() -> new RuntimeException("Expense Category Not Found with ID: " + id));
//	}
//
//	// deleteall
//
//	public void deleteall() {
//		ecr.deleteAll();
//	}

	// delete
	public void delete(long id) {
		ecr.deleteById(id);
	}

//	public ExpenseSubCatagoryEntity updatebyid(long id, ExpenseSubCatagoryEntity newece) {
//
//		ExpenseSubCatagoryEntity old = ecr.findById(id)
//				.orElseThrow(() -> new RuntimeException("Expense Category Not Found with ID: " + id));
//
//		old.setExpenseSubCatagoryName(newece.getExpenseSubCatagoryName());
//
//		return ecr.save(old);
////		old;
//
//	}
	
	
	
	
}
