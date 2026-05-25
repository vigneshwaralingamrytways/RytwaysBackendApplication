package com.rytways.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.DocumentParagraphEntity;

@Repository
public interface DocumentParagraphRepo extends JpaRepository<DocumentParagraphEntity, Long> {

	@Transactional
	void deleteByDocumentId(Long documentId);

	List<DocumentParagraphEntity> findByDocumentId(Long documentId);

}
