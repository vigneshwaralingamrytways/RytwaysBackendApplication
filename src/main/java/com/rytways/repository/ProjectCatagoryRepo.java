package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ProjectCatagoryEntity;

@Repository
public interface ProjectCatagoryRepo extends JpaRepository<ProjectCatagoryEntity, Long> {

}
