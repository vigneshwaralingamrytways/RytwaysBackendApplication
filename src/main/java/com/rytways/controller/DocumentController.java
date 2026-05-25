package com.rytways.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.model.DocumentEntity;
import com.rytways.model.DocumentParagraphEntity;
import com.rytways.repository.DocumentRepo;
import com.rytways.service.DocumentService;

@RequestMapping("/document")
@RestController
public class DocumentController {

	@Autowired
	DocumentService documentService;
	@Autowired
	DocumentRepo documentRepo;

	@GetMapping("/getAll/document")
	public List<DocumentEntity> getAllDocuments() {
		return documentService.getAllDocuments();
	}
	
	@GetMapping("/getAllDocumentBy/{documentId}")
	public List<DocumentParagraphEntity> getByDocument(@PathVariable Long documentId) {
	    return documentService.getByDocument(documentId);
	}

	@PostMapping("/createDocument")
	public DocumentEntity createDocument(@RequestBody DocumentEntity document) {
		return documentService.createDocument(document);

	}

//	@PutMapping("/update/paragraph")
//	public DocumentEntity updateParagraph(@RequestBody DocumentEntity document) {
//
//		return documentService.updateParagraph(document.getDocumentId(), document.getParagraph());
//
//	}

	@DeleteMapping("/delete/{documentId}")

	public String delete(@PathVariable Long documentId) {
		return documentService.deleteDocument(documentId);
	}

	@GetMapping("/generate/{documentId}")
	public ResponseEntity<String> generatePdf(@PathVariable Long documentId) {
		try {
			StreamingResponseBody savedPath = documentService.generateAndSaveDocumentReport(documentId);
			documentRepo.findByDocumentId(documentId).get(0).setIsPdfGenerated(true);
			return ResponseEntity.ok("File Saved Successfully at: " + savedPath);
		} catch (Exception e) {
			e.printStackTrace();
			documentRepo.findByDocumentId(documentId).get(0).setIsPdfGenerated(false);
			return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
		}
	}

	@GetMapping("/download/{documentId}")
	public ResponseEntity<ByteArrayResource> download(@PathVariable Long documentId) throws IOException {
		return documentService.downloadPdf(documentId);
	}

}
