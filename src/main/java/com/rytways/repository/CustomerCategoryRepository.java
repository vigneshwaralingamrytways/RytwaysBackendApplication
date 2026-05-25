package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.CustomerCatagoryEntity;

@Repository
public interface CustomerCategoryRepository extends JpaRepository<CustomerCatagoryEntity, Long> {

}
