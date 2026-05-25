package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.DocumentEntity;

@Repository
public interface DocumentRepo extends JpaRepository<DocumentEntity, Long> {

	List<DocumentEntity> findByDocumentId(Long documentId);
}
