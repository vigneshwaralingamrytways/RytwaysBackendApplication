package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.InvoiceType;

@Repository
public interface InvoiceTypeRepo extends JpaRepository<InvoiceType, Long>, JpaSpecificationExecutor<InvoiceType> {

}