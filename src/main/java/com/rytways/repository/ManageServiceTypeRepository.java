package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ManageServiceTypeEntity;

@Repository
public interface ManageServiceTypeRepository extends JpaRepository<ManageServiceTypeEntity, Long> {
}
