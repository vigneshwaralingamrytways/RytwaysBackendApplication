package com.rytways.service;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.rytways.model.DocumentEntity;
import com.rytways.model.DocumentFeildsEntity;
import com.rytways.model.DocumentParagraphEntity;
import com.rytways.repository.DocumentFeildRepo;
import com.rytways.repository.DocumentParagraphRepo;
import com.rytways.repository.DocumentRepo;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

@Service
public class DocumentService {

	@Autowired
	DocumentRepo documentRepo;
	@Autowired
	DocumentParagraphRepo paragraphRepository;

	@Autowired
	DocumentFeildRepo feildsRepo;
	@Value("${upload.path}")
	private String uploadPath;

	public List<DocumentEntity> getAllDocuments() {

		return documentRepo.findAll();
	}

	public DocumentEntity createDocument(DocumentEntity document) {
		return documentRepo.save(document);
	}

//	public DocumentEntity updateParagraph(Long documentId, String newParagraph) {
//		DocumentEntity document = documentRepo.findById(documentId)
//				.orElseThrow(() -> new RuntimeException("Document not found with id: " + documentId));
//
//		document.setParagraph(document.getParagraph() + "\n" + newParagraph);
//		return documentRepo.save(document);
//
//	}

	public List<DocumentParagraphEntity> getByDocument(Long documentId) {
		return paragraphRepository.findByDocumentId(documentId);
	}

	public String deleteDocument(Long documentId) {
		paragraphRepository.deleteByDocumentId(documentId);
		feildsRepo.deleteByDocumentEntityDocumentId(documentId);
		documentRepo.deleteById(documentId);

		return "dcoument is deleted id is :" + documentId;
	}

	public StreamingResponseBody generateAndSaveDocumentReport(Long documentId) throws Exception {

		DocumentEntity document = documentRepo.findById(documentId)
				.orElseThrow(() -> new RuntimeException("Document not found"));

		Map<String, Object> parameters = new HashMap<>();

		parameters.put("Created By", "Rytways");
		parameters.put("documentTitle", document.getDocumentTitle());

		SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
		parameters.put("date", sdf.format(new Date()));

		List<DocumentParagraphEntity> paragraphs = paragraphRepository.findByDocumentId(documentId);
		List<DocumentFeildsEntity> fields = document.getDocumentsFeilds();

		List<String> processedParas = new ArrayList<>();
		for (DocumentParagraphEntity para : paragraphs) {

			String paragraphText = para.getParagraphText();

			if (paragraphText != null && fields != null) {

				for (DocumentFeildsEntity field : fields) {

					if (field.getFeildName() != null && field.getFeildValue() != null) {

						paragraphText = paragraphText.replace("#" + field.getFeildName(), field.getFeildValue());
						if(field.getFeildName().equalsIgnoreCase("name")) {
							parameters.put("name",field.getFeildValue()); 
						}
					}
					
				}
			}

			processedParas.add(paragraphText);
		}

		for (String para : processedParas) {
			System.out.println("para in processedparas:" + para);
		}
		parameters.put("para1", processedParas.size() > 0 ? processedParas.get(0) : "");
		parameters.put("para2", processedParas.size() > 1 ? processedParas.get(1) : "");
		parameters.put("para3", processedParas.size() > 2 ? processedParas.get(2) : "");
		parameters.put("email", "info@rytways.com");
		parameters.put("mobileNo", "95000 70051");
		parameters.put("webAddress", "www.rytways.com");

		if (document.getDocumentsFeilds() != null) {
			for (DocumentFeildsEntity field : document.getDocumentsFeilds()) {

				if (field.getFeildName() != null && field.getFeildId() != null) {
					parameters.put(field.getFeildName(), field.getFeildValue());
				}

			}
		}

		try {
			InputStream imgStream = getClass().getResourceAsStream("/static/rytways.png");
			if (imgStream != null) {
				parameters.put("logoImage", imgStream);
			}
		} catch (Exception e) {
			System.out.println(" Logo image is  not found" + e);
		}
		try {
			InputStream stampStream = getClass().getResourceAsStream("/static/stamp.png");
			if (stampStream != null) {
				parameters.put("stampImage", stampStream);
			}
		} catch (Exception e) {
			System.out.println(" stamp image is  not found" + e);
		}

		try {
			InputStream emailImg = getClass().getResourceAsStream("/static/mail2.jpg");
			if (emailImg != null) {
				parameters.put("emailImage", emailImg);
			}
		} catch (Exception e) {
			System.out.println("Email icon not found: " + e.getMessage());
		}
		try {
			InputStream webImg = getClass().getResourceAsStream("/static/web2.png");
			if (webImg != null) {
				parameters.put("webImage", webImg);
			}
		} catch (Exception e) {
			System.out.println("Web icon not found: " + e.getMessage());
		}
		try {
			InputStream phoneImg = getClass().getResourceAsStream("/static/phone2.png");
			if (phoneImg != null) {
				parameters.put("phoneImage", phoneImg);
			}
		} catch (Exception e) {
			System.out.println("Phone icon not found: " + e.getMessage());
		}

		InputStream headerStream = getClass().getResourceAsStream("/static/header2.png");
		if (headerStream != null)
			parameters.put("headerImage", headerStream);

		InputStream reportStream = getClass().getResourceAsStream("/static/offerLetter.jrxml");
		if (reportStream == null) {
			throw new FileNotFoundException("JRXML file not found ");
		}

		InputStream footer1Stream = getClass().getResourceAsStream("/static/footer1.png");

		if (footer1Stream != null)
			parameters.put("footerImage1", footer1Stream);

		InputStream footer2Stream = getClass().getResourceAsStream("/static/footer3.png");

		if (footer2Stream != null)
			parameters.put("footerImage2", footer2Stream);
		JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

		File directory = new File(uploadPath);
		if (!directory.exists()) {
			directory.mkdirs();
		}
		String fileName = document.getDocumentTitle() + ".pdf";
		String fullPath = uploadPath + (uploadPath.endsWith("/") ? "" : "/") + fileName;

		JasperExportManager.exportReportToPdfFile(jasperPrint, fullPath);
		System.out.println("PDF Saved Successfully at: " + fullPath);

		document.setPdfPath(fullPath);
		document.setIsPdfGenerated(true);
		documentRepo.save(document);

		byte[] pdfData = JasperExportManager.exportReportToPdf(jasperPrint);

//		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//		JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);

//		byte[] pdfData = byteArrayOutputStream.toByteArray();

		return outputStream -> outputStream.write(pdfData);

//
//		DocumentEntity document = documentRepo.findById(documentId)
//				.orElseThrow(() -> new RuntimeException("Document not found"));
//
//		String templateName = "static/offerLetter.jrxml";
//		if ("offerLetter".equalsIgnoreCase(document.getDocumentType())) {
//			templateName = "static/offerLetter.jrxml";
//		}
//		
//
//		InputStream reportStream = new ClassPathResource(templateName).getInputStream();
//		JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
//
//		Map<String, Object> parameters = new HashMap<>();
//		parameters.put("documentTitle", document.getDocumentTitle());
//
//		if (document.getDocumentsFeilds() != null) {
//			for (DocumentFeildsEntity field : document.getDocumentsFeilds()) {
//				parameters.put(field.getFeildName(), field.getFeildValue());
//			}
//		}
//
//		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());
//
//		String finalPath = uploadPath;
//		if (!finalPath.endsWith("/")) {
//			finalPath += "/";
//		}
//		finalPath += "generated_docs/";
//
//		File dir = new File(finalPath);
//		if (!dir.exists()) {
//			dir.mkdirs();
//		}
//
//		String fileName = "Document_" + document.getDocumentTitle() + ".pdf";
//		String fullFilePath = finalPath + fileName;
//
//		JasperExportManager.exportReportToPdfFile(jasperPrint, fullFilePath);
//
//		return fullFilePath;
	}

//	public byte[] generateDocumentReport(Long documentId) throws Exception {
//		return null;
//	}

	public ResponseEntity<ByteArrayResource> downloadPdf(Long documentId) throws IOException {

		DocumentEntity document = documentRepo.findById(documentId)
				.orElseThrow(() -> new RuntimeException("Document not found"));

		String filePath = document.getPdfPath();

		if (filePath == null || filePath.isEmpty()) {
			if (uploadPath != null && !uploadPath.isEmpty()) {
				String fileName = document.getDocumentTitle().replaceAll("\\s+", "_") + ".pdf";
				filePath = uploadPath + (uploadPath.endsWith("/") ? "" : File.separator) + fileName;
			} else {
				return ResponseEntity.badRequest().build();
			}
		}

		File file = new File(filePath);

		if (!file.exists()) {
			return ResponseEntity.notFound().build();
		}
		Path path = Paths.get(file.getAbsolutePath());
		ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));
//		HttpHeaders headers = new HttpHeaders();
//		headers.add(HttpHeaders.CONTENT_DISPOSITION,
//				"attachment; filename=\"" + document.getDocumentTitle() + ".pdf\"");
//		headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
//		headers.add("Pragma", "no-cache");
//		headers.add("Expires", "0");
//
//		return ResponseEntity.ok().headers(headers).contentLength(file.length()).contentType(MediaType.APPLICATION_PDF)
//				.body(resource);

		return ResponseEntity.ok().headers(this.headers(document.getDocumentTitle() + ".pdf"))
				.contentLength(file.length()).contentType(MediaType.parseMediaType("application/octet-stream"))
				.body(resource);
//		ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));
//
//		HttpHeaders headers = new HttpHeaders();
//		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getName());
//		headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
//		headers.add("Pragma", "no-cache");
//		headers.add("Expires", "0");
//
//		return ResponseEntity.ok().headers(headers).contentLength(file.length()).contentType(MediaType.APPLICATION_PDF)
//				.body(resource);
	}

	private HttpHeaders headers(String name) {

		HttpHeaders header = new HttpHeaders();
		header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + name);
		header.add("Cache-Control", "no-cache, no-store, must-revalidate");
		header.add("Pragma", "no-cache");
		header.add("Expires", "0");
		return header;

	}

	private String replaceParagraphFields(String paragraph, List<DocumentFeildsEntity> fields) {
		if (paragraph == null || fields == null)
			return paragraph;

		String result = paragraph;

		for (DocumentFeildsEntity field : fields) {
			if (field.getFeildName() != null && field.getFeildValue() != null) {
				result = result.replace("#" + field.getFeildName(), field.getFeildValue());
			}
		}
		return result;
	}

}
