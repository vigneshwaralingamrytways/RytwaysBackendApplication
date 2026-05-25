package com.rytways.repository;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.CountryNameMasterEntity;
@Repository
public interface CountryNameMasterRepo  extends JpaRepository<CountryNameMasterEntity,Long>{

	List<CountryNameMasterEntity> findAll(Specification<CountryNameMasterEntity> spec, Sort ascending);

}
