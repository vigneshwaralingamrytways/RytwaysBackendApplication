package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ServiceTypeEntity;
@Repository
public interface ServiceTypeRepo  extends JpaRepository<ServiceTypeEntity,Long>{

}
