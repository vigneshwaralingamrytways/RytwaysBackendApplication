package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ProjectTypeEntity;
@Repository
public interface ProjectTypeRepo  extends JpaRepository <ProjectTypeEntity,Long>{

}
