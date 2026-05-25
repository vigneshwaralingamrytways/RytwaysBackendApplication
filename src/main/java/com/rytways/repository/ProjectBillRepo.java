package com.rytways.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.ProjectBillEntity;

@Repository
public interface ProjectBillRepo extends JpaRepository<ProjectBillEntity, Long> {

	List<ProjectBillEntity> findByProjectId(Long projectId);

	@Query("SELECT SUM(p.utilizedAmount) FROM ProjectBillEntity p WHERE p.projectId = :projectId")
	BigDecimal getTotalUtilizedAmountByProjectId(@Param("projectId") Long projectId);

}
