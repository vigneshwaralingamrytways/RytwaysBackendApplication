package com.rytways.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.model.BankStatementsEntity;
import com.rytways.model.CompanyBankAccountsEntity;
import com.rytways.repository.BankStatementsRepository;
import com.rytways.repository.CompanyBankAccountsRepository;

@Service
public class BankStatementService {

	@Autowired
	BankStatementsRepository bankRepo;

	@Autowired
	DocsUploadSevice docsService;
	@Autowired
	CompanyBankAccountsRepository companyBankAccountsRepo;
	@Value("${upload.path}")
	private String uploadPath;

	public BankStatementsEntity saveBankStatement(Long companyBankAccountId, LocalDate selectedDate, String description,
			MultipartFile file) throws IOException {
//		Map<?, ?> retMap = docsService.uploadFile(file, 0L, description, "BANK_STATEMENT", year);
//
//		Map<?, ?> innerMap = (Map<?, ?>) retMap.get("retValues");
//		DocsUpload doc = innerMap != null ? (DocsUpload) innerMap.get("invoiceDocs") : null;
		Optional<CompanyBankAccountsEntity> bankAccountOpt = companyBankAccountsRepo.findById(companyBankAccountId);

		String generatedFileName = docsService.storeFileOnly(file, "bank_statement");
		BankStatementsEntity entity = new BankStatementsEntity();
		entity.setMonth(selectedDate.getMonth().name());
		entity.setYear(String.valueOf(selectedDate.getYear()));
		entity.setDescription(description);
		entity.setFileName(file.getOriginalFilename());
		entity.setGeneratedFileName(generatedFileName);
		String fullPath = uploadPath + (uploadPath.endsWith("/") ? "" : "/") + "bank_statement/";
		entity.setFilePath(fullPath);

		return bankRepo.save(entity);
	}

	public BankStatementsEntity getBankStatement(Long id) {
		return bankRepo.findById(id).orElse(null);
	}

	public List<BankStatementsEntity> getAll() {
		return bankRepo.findAll();
	}

	public String deleteBankStatement(Long id) {
		Optional<BankStatementsEntity> entity = bankRepo.findById(id);
		if (entity == null) {
			return "Bank statement not found!";
		}
		String fullFilePath = entity.get().getFilePath() + "/" + entity.get().getGeneratedFileName();

		File file = new File(fullFilePath);
		if (file.exists()) {
			file.delete();
		}
		bankRepo.deleteById(id);
		return "deleted succusfully" + id;
	}

//	public ResponseEntity<ByteArrayResource> downloadFile(@PathVariable Long id) throws IOException {
//		Optional<BankStatementsEntity> entity = bankRepo.findById(id);
//		if (entity == null) {
//			return ResponseEntity.notFound().build();
//		}
//
//		return docsService.downloadFile(entity.get().getGeneratedFileName());
//	}

	private HttpHeaders headers(String name) {

		HttpHeaders header = new HttpHeaders();
		header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + name);
		header.add("Cache-Control", "no-cache, no-store, must-revalidate");
		header.add("Pragma", "no-cache");
		header.add("Expires", "0");
		return header;

	}

	public ResponseEntity<ByteArrayResource> downloadFile(@PathVariable Long id) throws IOException {

		Optional<BankStatementsEntity> entityOpt = bankRepo.findById(id);
		if (!entityOpt.isPresent()) {
			return ResponseEntity.notFound().build();
		}

		BankStatementsEntity entity = entityOpt.get();

		String finalPath = uploadPath;
		if (!finalPath.endsWith("/")) {
			finalPath += "/";
		}
		finalPath += "bank_statement/";

		File file = new File(finalPath + entity.getGeneratedFileName());

		if (!file.exists()) {
			file = new File(finalPath + entity.getFileName());
			if (!file.exists()) {
				return ResponseEntity.notFound().build();
			}
		}

		Path path = Paths.get(file.getAbsolutePath());
		ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));

		return ResponseEntity.ok().headers(this.headers(entity.getFileName())).contentLength(file.length())
				.contentType(MediaType.parseMediaType("application/octet-stream")).body(resource);

//		return ResponseEntity.ok().headers(this.headers(entity.getFileName())).contentLength(file.length())
//				.contentType(MediaType.APPLICATION_OCTET_STREAM).body(resource);
	}

}
