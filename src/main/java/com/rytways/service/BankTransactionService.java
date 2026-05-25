package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.BankTransaction;
import com.rytways.repository.BankTransactionRepo;

@Service
public class BankTransactionService {
@Autowired
BankTransactionRepo bankTransactionRepo; 

public List<BankTransaction> getAll() {
	return bankTransactionRepo.findAll();
}

}
