package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ManageInvoiceTypeEntity;

@Repository
public interface ManageInvoiceTypeRepo extends JpaRepository<ManageInvoiceTypeEntity, Long> {

}
