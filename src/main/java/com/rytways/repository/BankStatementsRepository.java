package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.BankStatementsEntity;

@Repository
public interface BankStatementsRepository extends JpaRepository<BankStatementsEntity, Long> {
}
