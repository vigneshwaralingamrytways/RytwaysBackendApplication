package com.rytways.repository;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.model.StatusMaster;

@Repository
public interface StatusMasterRepo extends JpaRepository<StatusMaster, Long> {

	List<StatusMaster> findAll(Specification<StatusMaster> spec, Sort ascending);

	StatusMaster findByStatusName(String statusName);

	@Query("SELECT s FROM StatusMaster s WHERE s.statusId IN (4, 5, 6, 7)")
	List<StatusMaster> findRequestedStatuses();

	List<StatusMaster> findAllByStatusType(String sttausType);
}
