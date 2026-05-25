package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ManageCustomerEntity;
import com.rytways.model.ManageSupplierEntity;

@Repository
public interface ManageSupplierRepo extends JpaRepository<ManageSupplierEntity, Long> {
	boolean existsByEmail(String email);

	boolean existsByGstNo(String gstNo);

	boolean existsByPanNo(String panNo);

	Optional<ManageSupplierEntity> findByPanNo(String panNo);

	Optional<ManageSupplierEntity> findByGstNo(String gstNo);
}
