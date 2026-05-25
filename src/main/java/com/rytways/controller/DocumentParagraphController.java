package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.DocumentParagraphEntity;
import com.rytways.service.DocumentParagraphService;

@RestController

@RequestMapping("/paragraph")
public class DocumentParagraphController {

	@Autowired

	DocumentParagraphService service;

	@GetMapping("/getAll")
	public List<DocumentParagraphEntity> getAll() {
		return service.getAllPara();
	}

	@GetMapping("/getAll/{documentId}")
	public List<DocumentParagraphEntity> getAllByDocumentId(@PathVariable Long documentId) {
		return service.getAllByDocument(documentId);
	}

	@PostMapping("/create")
	public DocumentParagraphEntity create(@RequestBody DocumentParagraphEntity para) {
		return service.createPara(para);
	}

	@DeleteMapping("/delete/{paragraphId}")
	public String delete(@PathVariable Long paragraphId) {
		return service.delete(paragraphId);
	}

}
