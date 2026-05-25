package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.DocumentFeildsEntity;

@Repository
public interface DocumentFeildRepo extends JpaRepository<DocumentFeildsEntity, Long> {

	List<DocumentFeildsEntity> findByDocumentEntityDocumentId(Long documentId);
//	Object findByDocumentId(Long documentId);

	void deleteByDocumentEntityDocumentId(Long documentId);

//	void findyDocumentDocumentId(Long documentId);
}
