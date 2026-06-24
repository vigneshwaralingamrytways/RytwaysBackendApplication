package com.rytways.service;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.model.DocsUpload;
import com.rytways.repository.DocsUploadRepo;

@Service
public class DocsUploadSevice {

	@Autowired
	DocsUploadRepo docsRepo;

	@Value("${upload.path}")
	private String uploadPath;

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

	public ResponseEntity<ByteArrayResource> viewFile(Long referenceId) throws IOException {

		List<DocsUpload> documents = docsRepo.findByReferenceId(referenceId);

		DocsUpload doc = documents.get(0);
		String fileName = doc.getGeneratedFileName();
		String finalDir = getFinalPath(doc.getReferenceType());
		File file = new File(finalDir + fileName);

		Path path = Paths.get(file.getAbsolutePath());
		ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));
		String contentType = "application/octet-stream";
		String fileNameLower = fileName.toLowerCase();
		if (fileNameLower.endsWith(".png"))
			contentType = "image/png";
		else if (fileNameLower.endsWith(".jpg") || fileNameLower.endsWith(".jpeg"))
			contentType = "image/jpeg";
		else if (fileNameLower.endsWith(".pdf"))
			contentType = "application/pdf";

		return ResponseEntity.ok().contentType(MediaType.parseMediaType(contentType)).body(resource);

//		return ResponseEntity.ok().contentType(MediaType.parseMediaType("image/png")).body(resource);

	}

	public List<DocsUpload> getAllFileByReferenceId(Long referenceId) {
		return docsRepo.findByReferenceId(referenceId);
	}

	public ResponseEntity<?> deleteEntity(DocsUpload docs) {
		docsRepo.deleteById(docs.getDocsId());
		return new ResponseEntity<>("Entity deleted successfully", HttpStatus.OK);
	}

	public ResponseEntity<String> deletFile(int id) {

		docsRepo.deleteByDocsId((int) id);
		return new ResponseEntity<>("Entity deleted successfully", HttpStatus.OK);
	}

	private HttpHeaders headers(String name) {

		HttpHeaders header = new HttpHeaders();
		header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + name);
		header.add("Cache-Control", "no-cache, no-store, must-revalidate");
		header.add("Pragma", "no-cache");
		header.add("Expires", "0");
		return header;

	}

	public ResponseEntity<ByteArrayResource> downloadFile(String fileName) throws IOException {

//		 String fileName = poQuote.getGeneratedFileName();
		// Load file as Resource

		DocsUpload doc = docsRepo.findByGeneratedFileName(fileName);
		String finalPath = getFinalPath(doc.getReferenceType());

		Path filePath = Paths.get(finalPath).resolve(fileName).normalize();
		try {

			String name = "";

			File file = new File(finalPath + fileName);
			Path path = Paths.get(file.getAbsolutePath());
			ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));

			return ResponseEntity.ok().headers(this.headers(fileName)).contentLength(file.length())
					.contentType(MediaType.parseMediaType("application/octet-stream")).body(resource);
			// Resource resource = new UrlResource(filePath.toUri());
			/*
			 * if (resource.exists()) { // Check if the file exists
			 * 
			 * // Set content type header HttpHeaders headers = new HttpHeaders();
			 * headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
			 * headers.setContentDispositionFormData("attachment", fileName);
			 * 
			 * // Return the file as ResponseEntity return
			 * ResponseEntity.ok().headers(headers).body(resource); } else { return
			 * ResponseEntity.notFound().build(); }
			 */
		} catch (MalformedURLException e) {
			return ResponseEntity.notFound().build();
		}
	}

	@Transactional
	public Map uploadFile(MultipartFile file, Long referenceId, String remarks, String referenceType,
			String financialYear) {

		DocsUpload invoiceDocs = new DocsUpload();
		String finalPath = getFinalPath(referenceType);
		try {
			System.out.println("file Uplaod Is Called At:" + LocalDate.now());
			// Save the file to the database
			invoiceDocs.setReferenceId(referenceId);
			invoiceDocs.setRemarks(remarks);
			invoiceDocs.setReferenceType(referenceType);

			System.out.println("file name:" + file.getOriginalFilename());

//			if ("SALES".equalsIgnoreCase(referenceType) || "PURCHASE".equalsIgnoreCase(referenceType)
//					|| "EXPENSE".equalsIgnoreCase(referenceType)) {
			String fy = getFInancialYear(financialYear);
			invoiceDocs.setFinancialYear(fy);
//			}
//			if ("SALES".equalsIgnoreCase(referenceType)) {
//				uploadPath = uploadPath + "sales/";
//			} else if ("PURCHASE".equalsIgnoreCase(referenceType)) {
//				uploadPath = uploadPath + "purchase/";
//			} else if ("EXPENSE".equalsIgnoreCase(referenceType)) {
//				uploadPath = uploadPath + "expense/";
//			} else if ("PROJECT".equalsIgnoreCase(referenceType)) {
//				uploadPath = uploadPath + "project/";
//			} else if ("EMPLOYEE".equalsIgnoreCase(referenceType)) {
//				uploadPath = uploadPath + "hr/";
//			}

			invoiceDocs.setFileName(file.getOriginalFilename());
			// Set other file attributes if needed
			file.getContentType();
			System.out.println("filename content type:" + file.getContentType());
			System.out.println("file name" + invoiceDocs.getFileName());
			if (file.getOriginalFilename() != null && file.getOriginalFilename().contains(".")) {
				String extention = file.getOriginalFilename()
						.substring(file.getOriginalFilename().lastIndexOf(".") + 1);
				invoiceDocs.setFileType(extention);
			} else {
				invoiceDocs.setFileType("unknown");
			}
//			String extention = invoiceDocs.getFileName().split("\\.")[1];
//			invoiceDocs.setFileType(extention);
			String generatedFileName = randomString(24) + "." + invoiceDocs.getFileType();

			invoiceDocs.setGeneratedFileName(generatedFileName);
			invoiceDocs.setFilePath(finalPath);

			invoiceDocs = docsRepo.save(invoiceDocs);

//			invoiceDocs = docsRepo.findById(invoiceDocs.getDocsId()).get();

			// Save the file to a directory if required
			file.transferTo(new File(finalPath + invoiceDocs.getGeneratedFileName()));

			Map map = new HashMap();
			map.put("invoiceDocs", invoiceDocs);
			map.put("message", "File Uploaded Successfully");
			map.put("status", 1);
			Map retValues = new HashMap();
			retValues.put("retValues", map);
			System.out.println("file Uplaod Is Returned At success:" + LocalDate.now());
			return retValues;

		} catch (Exception e) {
			e.printStackTrace();
			Map map = new HashMap();
			map.put("invoiceDocs", invoiceDocs);
			map.put("message", "File Uploaded UnSuccessfull");
			map.put("status", 0);
			Map retValues = new HashMap();
			retValues.put("retValues", map);
			System.out.println("file Uplaod Is Returned Failed At:" + LocalDate.now());
			return retValues;
		}
	}

	public static String randomString(int length) {

		char[] ALPHANUMERIC = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();

		StringBuilder random = new StringBuilder();

		for (int i = 0; i < length; i++) {
			int index = (int) (Math.random() * ALPHANUMERIC.length);
			random.append(ALPHANUMERIC[index]);
		}
		return random.toString();
	}

	public String storeFileOnly(MultipartFile file, String folderName) throws IOException {

		String finalPath = uploadPath;
		if (!finalPath.endsWith("/")) {
			finalPath += "/";
		}

		finalPath += folderName + "/";

		createDirectory(finalPath);

		String originalFilename = file.getOriginalFilename();
		String extension = "unknown";
		if (originalFilename != null && originalFilename.contains(".")) {
			extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
		}
		String generatedFileName = randomString(24) + "." + extension;

		File dest = new File(finalPath + generatedFileName);
		file.transferTo(dest);

		return generatedFileName;
	}

	public Map<String, Object> uploadProfilePhotoOnly(MultipartFile file, Long employeeId) {
		DocsUpload profileDoc = new DocsUpload();
		String referenceType = "EMPLOYEE_PROFILE";
		String finalPath = getFinalPath(referenceType); // ???? Path method-??? ??????????????
		try {
			System.out.println("Uploading Profile Photo: " + file.getOriginalFilename());
			profileDoc.setReferenceId(employeeId);
			profileDoc.setRemarks("Profile Photo");
			profileDoc.setReferenceType(referenceType);
			profileDoc.setFinancialYear(null);
			profileDoc.setFileName(file.getOriginalFilename());
			if (file.getOriginalFilename() != null && file.getOriginalFilename().contains(".")) {
				String extention = file.getOriginalFilename()
						.substring(file.getOriginalFilename().lastIndexOf(".") + 1);
				profileDoc.setFileType(extention);
			} else {
				profileDoc.setFileType("unknown");
			}
			String generatedFileName = randomString(24) + "." + profileDoc.getFileType();
			profileDoc.setGeneratedFileName(generatedFileName);
			profileDoc.setFilePath(finalPath);
			Optional<List<DocsUpload>> existing = docsRepo.findByReferenceIdAndReferenceType(employeeId, referenceType);
			profileDoc = docsRepo.save(profileDoc);
			file.transferTo(new File(finalPath + profileDoc.getGeneratedFileName()));
			Map<String, Object> map = new HashMap<>();
			map.put("invoiceDocs", profileDoc);
			map.put("message", "Profile Photo Uploaded Successfully");
			map.put("status", 1);
			Map<String, Object> retValues = new HashMap<>();
			retValues.put("retValues", map);
			return retValues;

		} catch (Exception e) {
			e.printStackTrace();
			Map<String, Object> map = new HashMap<>();
			map.put("message", "Profile Photo Upload Failed: " + e.getMessage());
			map.put("status", 0);
			Map<String, Object> retValues = new HashMap<>();
			retValues.put("retValues", map);
			return retValues;

		}

	}

	public Map<String, Object> deleteProfilePhoto(Long employeeId) {
		Map<String, Object> map = new HashMap<>();
		String referenceType = "EMPLOYEE_PROFILE";
		try {
			Optional<List<DocsUpload>> existing = docsRepo.findByReferenceIdAndReferenceType(employeeId, referenceType);

			if (existing.isPresent() && !existing.get().isEmpty()) {
				List<DocsUpload> filesToDelete = existing.get();
				for (DocsUpload doc : filesToDelete) {
					try {
						File file = new File(doc.getFilePath() + doc.getGeneratedFileName());
						if (file.exists()) {
							file.delete();
						}
					} catch (Exception e) {
						e.printStackTrace();
					}

				}

				docsRepo.deleteAll(filesToDelete);
				map.put("message", "Profile Photo Deleted Successfully");
				map.put("status", 1);
			} else {
				map.put("message", "No photo found to delete");
				map.put("status", 0);
			}

		} catch (Exception e) {
			e.printStackTrace();
			map.put("message", "Error deleting photo");
			map.put("status", 0);
		}

		Map<String, Object> retValues = new HashMap<>();
		retValues.put("retValues", map);
		return retValues;
	}
}
