package com.rytways.repository;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.CurrencyMasterEntity;

@Repository
public interface CurrencyMasterRepo  extends JpaRepository<CurrencyMasterEntity,Long>{

	List<CurrencyMasterEntity> findAll(Specification<CurrencyMasterEntity> spec, Sort ascending);

	
	
	
}
