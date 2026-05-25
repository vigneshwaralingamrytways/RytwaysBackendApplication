package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.rytways.model.ManageCustomerEntity;

@Repository
public interface ManageCustomerRepo extends JpaRepository<ManageCustomerEntity, Long> {

	boolean existsByCustomerCode(String customerCode);

	boolean existsByEmail(String email);

	boolean existsByGstNo(String gstNo);

	boolean existsByPanNo(String panNo);

	Optional<ManageCustomerEntity> findByPanNo(String panNo);

	Optional<ManageCustomerEntity> findByGstNo(String gstNo);
}
