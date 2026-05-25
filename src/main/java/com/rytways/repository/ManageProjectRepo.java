package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ManageProject;

@Repository
public interface ManageProjectRepo extends JpaRepository<ManageProject, Long> {

	ManageProject findTopByQuatationReferenceNoStartingWithOrderByQuatationReferenceNoDesc(String prefix);

}
