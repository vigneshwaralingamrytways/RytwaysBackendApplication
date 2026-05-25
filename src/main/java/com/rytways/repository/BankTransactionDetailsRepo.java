package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.BankTransactionDetailsEntity;

@Repository
public interface BankTransactionDetailsRepo extends JpaRepository<BankTransactionDetailsEntity, Long> {

	@Query(value = "SELECT voucher_no FROM bank_transaction_details_entity WHERE voucher_no LIKE :yearPrefix% ORDER BY voucher_no DESC LIMIT 1", nativeQuery = true)
	String findMaxVoucherNo(@Param("yearPrefix") String yearPrefix);
}
