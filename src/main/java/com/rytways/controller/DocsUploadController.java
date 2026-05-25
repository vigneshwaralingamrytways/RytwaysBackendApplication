package com.rytways.controller;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.model.DocsUpload;
import com.rytways.repository.DocsUploadRepo;
import com.rytways.service.DocsUploadSevice;

@RestController
@RequestMapping("/docsUpload")
public class DocsUploadController {

	@Autowired
	private DocsUploadRepo docsRepo;
	@Autowired
	private DocsUploadSevice docsService;

	@Value("${upload.path}")
//	private String uploadPath = "/downloads/downloads/SRIPATHI/Uploads/";
	private String uploadPath;

	public static String randomString(int length) {

		char[] ALPHANUMERIC = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();

		StringBuilder random = new StringBuilder();

		for (int i = 0; i < length; i++) {
			int index = (int) (Math.random() * ALPHANUMERIC.length);
			random.append(ALPHANUMERIC[index]);
		}
		return random.toString();
	}

	@PostMapping("/uploadFile")
	public Map uploadFile(@RequestParam("file") MultipartFile file, @RequestParam("referenceId") Long referenceId,
			@RequestParam("remarks") String remarks, @RequestParam("referenceType") String referenceType,
			@RequestParam("financialYear") String financialYear) {

		return docsService.uploadFile(file, referenceId, remarks, referenceType, financialYear);

//		DocsUpload invoiceDocs = new DocsUpload();
//		String finalPath = getFinalPath(referenceType);
//		try {
//			// Save the file to the database
//			invoiceDocs.setReferenceId(referenceId);
//			invoiceDocs.setRemarks(remarks);
//			invoiceDocs.setReferenceType(referenceType);
//			;
//			System.out.println("file name:" + file.getOriginalFilename());
//
////			if ("SALES".equalsIgnoreCase(referenceType) || "PURCHASE".equalsIgnoreCase(referenceType)
////					|| "EXPENSE".equalsIgnoreCase(referenceType)) {
//			String fy = getFInancialYear(financialYear);
//			invoiceDocs.setFinancialYear(fy);
////			}
////			if ("SALES".equalsIgnoreCase(referenceType)) {
////				uploadPath = uploadPath + "sales/";
////			} else if ("PURCHASE".equalsIgnoreCase(referenceType)) {
////				uploadPath = uploadPath + "purchase/";
////			} else if ("EXPENSE".equalsIgnoreCase(referenceType)) {
////				uploadPath = uploadPath + "expense/";
////			} else if ("PROJECT".equalsIgnoreCase(referenceType)) {
////				uploadPath = uploadPath + "project/";
////			} else if ("EMPLOYEE".equalsIgnoreCase(referenceType)) {
////				uploadPath = uploadPath + "hr/";
////			}
//
//			invoiceDocs.setFileName(file.getOriginalFilename());
//			// Set other file attributes if needed
//			file.getContentType();
//			System.out.println("filename content type:" + file.getContentType());
//			System.out.println("file name" + invoiceDocs.getFileName());
//			if (file.getOriginalFilename() != null && file.getOriginalFilename().contains(".")) {
//				String extention = file.getOriginalFilename()
//						.substring(file.getOriginalFilename().lastIndexOf(".") + 1);
//				invoiceDocs.setFileType(extention);
//			} else {
//				invoiceDocs.setFileType("unknown");
//			}
////			String extention = invoiceDocs.getFileName().split("\\.")[1];
////			invoiceDocs.setFileType(extention);
//			String generatedFileName = randomString(24) + "." + invoiceDocs.getFileType();
//
//			invoiceDocs.setGeneratedFileName(generatedFileName);
//			invoiceDocs.setFilePath(finalPath);
//
//			invoiceDocs = docsRepo.save(invoiceDocs);
//
//			invoiceDocs = docsRepo.findById(invoiceDocs.getDocsId()).get();
//
//			// Save the file to a directory if required
//			file.transferTo(new File(finalPath + invoiceDocs.getGeneratedFileName()));
//
//			Map map = new HashMap();
//			map.put("invoiceDocs", invoiceDocs);
//			map.put("message", "File Uploaded Successfully");
//			map.put("status", 1);
//			Map retValues = new HashMap();
//			;
//			retValues.put("retValues", map);
//			return retValues;
//
//		} catch (Exception e) {
//			e.printStackTrace();
//			Map map = new HashMap();
//			map.put("invoiceDocs", invoiceDocs);
//			map.put("message", "File Uploaded UnSuccessfull");
//			map.put("status", 0);
//			Map retValues = new HashMap();
//			;
//			retValues.put("retValues", map);
//			return retValues;
//		}
	}

	@GetMapping("/download/{fileName}")
	public ResponseEntity<ByteArrayResource> downloadFile(@PathVariable String fileName) throws IOException {

		return docsService.downloadFile(fileName);

//		 String fileName = poQuote.getGeneratedFileName();
		// Load file as Resource

//		DocsUpload doc = docsRepo.findByGeneratedFileName(fileName);
//		String finalPath = getFinalPath(doc.getReferenceType());
//
//		Path filePath = Paths.get(finalPath).resolve(fileName).normalize();
//		try {
//
//			String name = "";
//
//			File file = new File(finalPath + fileName);
//			Path path = Paths.get(file.getAbsolutePath());
//			ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));
//
//			return ResponseEntity.ok().headers(this.headers(fileName)).contentLength(file.length())
//					.contentType(MediaType.parseMediaType("application/octet-stream")).body(resource);
//			// Resource resource = new UrlResource(filePath.toUri());
//			/*
//			 * if (resource.exists()) { // Check if the file exists
//			 * 
//			 * // Set content type header HttpHeaders headers = new HttpHeaders();
//			 * headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
//			 * headers.setContentDispositionFormData("attachment", fileName);
//			 * 
//			 * // Return the file as ResponseEntity return
//			 * ResponseEntity.ok().headers(headers).body(resource); } else { return
//			 * ResponseEntity.notFound().build(); }
//			 */
//		} catch (MalformedURLException e) {
//			return ResponseEntity.notFound().build();
//		}
	}

//	private HttpHeaders headers(String name) {
//
//		HttpHeaders header = new HttpHeaders();
//		header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + name);
//		header.add("Cache-Control", "no-cache, no-store, must-revalidate");
//		header.add("Pragma", "no-cache");
//		header.add("Expires", "0");
//		return header;
//
//	}

	@PostMapping("/deleteDocs")
	public ResponseEntity<?> deleteEntity(@RequestBody DocsUpload docs) {

		return docsService.deleteEntity(docs);
	}

//
//	@PostMapping("/getDocsById")
//	public List<DocsUpload> uploadMultipleFiles(@RequestBody IdDto idDto) {
//
//		Optional<List<DocsUpload>> poQuotes = docsRepo
//				.findByReferenceIdAndReferenceTypeOrderByDocsIdDesc((long) idDto.getId(), idDto.getDocType());
//
//		return poQuotes.get();
//	}

	@GetMapping("/getUploadedFiles/{referenceId}")
	public List<DocsUpload> getAllFileByReferenceId(@PathVariable Long referenceId) {
		return docsService.getAllFileByReferenceId(referenceId);
	}

	@GetMapping("/view/{referenceId}")

	public ResponseEntity<ByteArrayResource> viewFile(@PathVariable Long referenceId) throws IOException {
		return docsService.viewFile(referenceId);

//		List<DocsUpload> documents = docsRepo.findByReferenceId(referenceId);
//
//		DocsUpload doc = documents.get(0);
//		String fileName = doc.getGeneratedFileName();
//		String finalDir = getFinalPath(doc.getReferenceType());
//		File file = new File(finalDir + fileName);
//
//		Path path = Paths.get(file.getAbsolutePath());
//		ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));
//
//		return ResponseEntity.ok().contentType(MediaType.parseMediaType("image/png")).body(resource);
//
	}

	public String getFInancialYear(String StringDate) {

		// "2026-01-06"

		LocalDate date = LocalDate.parse(StringDate);
		int year = date.getYear();
		int month = date.getMonthValue();

		if (month >= 4) {
			return "" + year + " - " + (year + 1);
		} else {
			return "" + (year - 1) + " - " + (year);
		}
	}

	private String getFinalPath(String referenceType) {
		String finalPath = uploadPath;
		if (!finalPath.endsWith("/")) {
			finalPath += "/";
		}
		if ("SALES".equalsIgnoreCase(referenceType))
			return finalPath + "sales/";
		if ("PURCHASE".equalsIgnoreCase(referenceType))
			return finalPath + "purchase/";
		if ("EXPENSE".equalsIgnoreCase(referenceType))
			return finalPath + "expense/";
		if ("PROJECT".equalsIgnoreCase(referenceType))
			return finalPath + "project/";
		if ("EMPLOYEE".equalsIgnoreCase(referenceType))
			return finalPath + "employee/";
		if ("PROFILE_PHOTO".equalsIgnoreCase(referenceType))
			return finalPath + "employee/profilePhoto/";
		if ("PURCHASE_PAYMENT".equalsIgnoreCase(referenceType))
			return finalPath + "purchase/payment/";
		if ("SALES_PAYMENT".equalsIgnoreCase(referenceType))
			return finalPath + "sales/payment/";
		if ("EXPENSE_PAYMENT".equalsIgnoreCase(referenceType))
			return finalPath + "expense/payment/";
//		return finalPath;
		String folderName = referenceType.toLowerCase().replaceAll("[^a-z0-9_-]", "");

		return createDirectory(finalPath + folderName + "/");
	}

	public String createDirectory(String path) {
		File dir = new File(path);
		if (!dir.exists()) {
			dir.mkdirs();
		}
		return path;
	}

	@PostMapping("/uploadProfilePhoto")
	public Map<String, Object> uploadProfilePhoto(@RequestParam("file") MultipartFile file,
			@RequestParam("employeeId") Long employeeId) {
		return docsService.uploadProfilePhotoOnly(file, employeeId);

	}

	@DeleteMapping("/deleteProfilePhoto")
	public Map<String, Object> deleteProfilePhoto(@RequestParam("employeeId") Long employeeId) {
		return docsService.deleteProfilePhoto(employeeId);

	}
}
