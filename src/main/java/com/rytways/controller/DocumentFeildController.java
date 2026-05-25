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

import com.rytways.model.DocumentFeildsEntity;
import com.rytways.service.DocumentFeildService;

@RestController
@RequestMapping("/feilds")
public class DocumentFeildController {

	@Autowired
	DocumentFeildService documentFeildService;

	@PostMapping("/createFeilds")
	public DocumentFeildsEntity create(@RequestBody DocumentFeildsEntity feilds) {
		return documentFeildService.createFeilds(feilds);
	}

	@GetMapping("/getAll")
	public List<DocumentFeildsEntity> getAllFeilds() {
		return documentFeildService.getAllFeilds();
	}

	@GetMapping("/getAll/{documentId}")
	public List<DocumentFeildsEntity> getAllDocumentFeilds(@PathVariable Long documentId) {
		return documentFeildService.getAllFeildsForDocument(documentId);
	}

	@DeleteMapping("/delete/{feildId}")
	public String deletefeild(@PathVariable Long feildId) {
		return documentFeildService.deleteFeild(feildId);
	}
}
