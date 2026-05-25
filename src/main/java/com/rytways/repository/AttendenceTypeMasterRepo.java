package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.AttendenceTypeMasterEntity;




@Repository
public interface AttendenceTypeMasterRepo extends JpaRepository<AttendenceTypeMasterEntity,Long> {

}
