package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.DocsUpload;

@Repository
public interface DocsUploadRepo extends JpaRepository<DocsUpload, Integer>, JpaSpecificationExecutor<DocsUpload> {

//	Optional<List<DocsUpload>> findByReferenceIdAndReferenceTypeOrderBy(Long referenceId, String referenceType);
//
//	Optional<List<DocsUpload>> findByReferenceIdAndReferenceTypeOrderByDocsIdDesc(long id, String docType);
//
//	Optional<List<DocsUpload>> findByReferenceIdAndReferenceTypeOrderByDocsIdDesc(Long referenceId,
//			String referenceType);
	Optional<List<DocsUpload>> findByReferenceIdAndReferenceTypeOrderByDocsIdDesc(Long referenceId,
			String referenceType);

	List<DocsUpload> findByReferenceId(Long referenceId);

	DocsUpload findByGeneratedFileName(String fileName);

	void deleteByDocsId(int id);

	Optional<List<DocsUpload>> findByReferenceIdAndReferenceType(Long employeeId, String referenceType);
}
