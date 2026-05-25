package com.rytways.repository;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.StateMasterEntity;

@Repository
public interface StateMasterRepo extends JpaRepository<StateMasterEntity, Long> {

	List<StateMasterEntity> findAll(Specification<StateMasterEntity> spec, Sort ascending);

//	List<StateMasterEntity> findAllByStatusType(String statusType);

}
