package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.SupplierMasterEntity;

@Repository
public interface SupplierMasterRepo extends JpaRepository<SupplierMasterEntity,Long> {

}
