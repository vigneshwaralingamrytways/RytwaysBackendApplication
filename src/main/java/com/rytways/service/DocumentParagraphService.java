package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.DocumentParagraphEntity;
import com.rytways.repository.DocumentParagraphRepo;

@Service
public class DocumentParagraphService {

	@Autowired
	DocumentParagraphRepo paragraphRepo;

	public DocumentParagraphEntity createPara(DocumentParagraphEntity para) {
		return paragraphRepo.save(para);
	}

	public List<DocumentParagraphEntity> getAllPara() {
		return paragraphRepo.findAll();

	}

	public List<DocumentParagraphEntity> getAllByDocument(Long documentId) {
		return paragraphRepo.findByDocumentId(documentId);
	}

	public String delete(Long paragraphId) {
		paragraphRepo.deleteById(paragraphId);
		return "para is deleted id is :" + paragraphId;
	}
}
