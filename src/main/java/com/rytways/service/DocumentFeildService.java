package com.rytways.service;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.DocumentFeildsEntity;
import com.rytways.repository.DocumentFeildRepo;
import com.rytways.repository.DocumentRepo;

@Service
public class DocumentFeildService {

	@Autowired
	DocumentFeildRepo documentFeildRepo;
	@Autowired
	DocumentRepo documentRepo;

	public DocumentFeildsEntity createFeilds(DocumentFeildsEntity feilds) {
//		System.out.println("before save the feulds" + feilds);
//		feilds.setDoucumentId(feilds.get));
//		System.out.println("after save the feulds" + feilds);
		return documentFeildRepo.save(feilds);

	}

	public List<DocumentFeildsEntity> getAllFeilds() {
		return documentFeildRepo.findAll();
	}

	public List<DocumentFeildsEntity> getAllFeildsForDocument(Long documentId) {
		return documentFeildRepo.findByDocumentEntityDocumentId(documentId);
	}

	public String deleteFeilds(Long feildId) {
		documentFeildRepo.deleteById(feildId);

		return "feild is deleted " + feildId;
	}

	@Transactional
	public String deleteFeild(Long feildId) {
//		documentFeildRepo.delete(documentFeildRepo.findById(feildId)
//				.orElseThrow(() -> new RuntimeException("Cannot find this id: " + feildId)));

//		List<DocumentEntity> allDocuments = documentRepo.findByDocumentId(feildId);
//		for (DocumentEntity doc : allDocuments) {
//
//			doc.setDocumentsFeilds(null);
//		}

		documentFeildRepo.deleteById(feildId);
		return "feild is delete id is: " + feildId;
	}
}
