package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ProjectProposalItemEntity;

@Repository
public interface ProjectProposalItemRepo  extends JpaRepository<ProjectProposalItemEntity,Long>{

	List<ProjectProposalItemEntity> getItemsByProjectId(Long projectId);

}
