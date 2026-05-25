package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.BankTransactionReferenceEntity;

@Repository
public interface BankTransactionReferenceRepo extends JpaRepository<BankTransactionReferenceEntity, Long> {

	List<BankTransactionReferenceEntity> findByBankTransaction_TransactionId(Long transactionId);

}
