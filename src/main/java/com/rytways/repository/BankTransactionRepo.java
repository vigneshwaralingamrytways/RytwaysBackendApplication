package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.BankTransaction;
@Repository
public interface BankTransactionRepo extends JpaRepository<BankTransaction, Long> {

}
