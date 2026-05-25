package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.model.MakeRequestEntity;
import com.rytways.model.StatusMaster;

@Repository
public interface MakeRequestRepo extends JpaRepository<MakeRequestEntity, Long> {

	List<MakeRequestEntity> findByStatus_StatusId(long statusId);

	List<MakeRequestEntity> findByStatus_StatusName(String statusName);

	List<MakeRequestEntity> findByUserId(int userId);

//	MakeRequestEntity findByEmployeeId(long employeeId);

//	List<MakeRequestEntity> findByEmployee_EmployeeId(long employeeId);
	 

}
