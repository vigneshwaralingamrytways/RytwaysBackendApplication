package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ComponentTypeMaster;

@Repository
public interface ComponentTypeRepo  extends JpaRepository<ComponentTypeMaster,Long>{

}
