package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.rytways.model.CompanyBankAccountsEntity;

import java.util.List;

public interface CompanyBankAccountsRepository extends JpaRepository<CompanyBankAccountsEntity, Long> {

//	List<CompanyBankAccountsEntity> findByReferenceId(Long customerId);

//	List<CompanyBankAccountsEntity> findByCustomer_CustomerId(Long customerId);

//    List<CompanyBankAccountsEntity> findByCompanyId(Long companyId);
}
