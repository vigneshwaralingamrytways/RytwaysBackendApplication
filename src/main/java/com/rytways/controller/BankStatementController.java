package com.rytways.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.model.BankStatementsEntity;
import com.rytways.service.BankStatementService;
import com.rytways.service.DocsUploadSevice;

@RestController
@RequestMapping("/bankStatements")
public class BankStatementController {

	@Autowired
	private BankStatementService bankService;

	@Autowired
	private DocsUploadSevice docsService;

	@PostMapping("/create")
	public BankStatementsEntity createBankStatement(@RequestParam("bankId") Long bankId,
		    @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
			@RequestParam String description, @RequestParam MultipartFile file) throws IOException {

		return bankService.saveBankStatement(bankId,date,description, file);
	}

	@GetMapping("/getAll")
	public List<BankStatementsEntity> getAllBankStatements() {
		return bankService.getAll();
	}

	@GetMapping("/download/{bankStatementId}")
	public ResponseEntity<ByteArrayResource> download(@PathVariable Long bankStatementId) throws IOException {
		return bankService.downloadFile(bankStatementId);
	}

	@DeleteMapping("/delete/{bankStatementId}")
	public String deleteBankStatement(@PathVariable Long bankStatementId) throws IOException {

		return bankService.deleteBankStatement(bankStatementId);

	}

}
