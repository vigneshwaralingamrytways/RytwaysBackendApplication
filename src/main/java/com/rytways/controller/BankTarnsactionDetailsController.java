package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.ReconcileTransactionMappingDTO;
import com.rytways.model.BankTransactionDetailsEntity;
import com.rytways.service.BankTransactionDetailsService;

@RestController
@RequestMapping("/bankTransactionDetails")
public class BankTarnsactionDetailsController {

	@Autowired
	BankTransactionDetailsService bankTarnsactionDetailsService;

	@GetMapping("/getAllTransaction")
	public List<BankTransactionDetailsEntity> getAllTransaction() {
		return bankTarnsactionDetailsService.getAllTransaction();
	}

	@PostMapping("/createTransaction")
	public BankTransactionDetailsEntity createTransaction(
			@RequestBody BankTransactionDetailsEntity BankTransactionDetailsEntity) {
		return bankTarnsactionDetailsService.createTranaction(BankTransactionDetailsEntity);
	}

	@PostMapping("/mappingInvoices/{invoiceIds}/{transactionId}")
	public ResponseEntity<Object> mappingInvoices(@PathVariable List<Long> invoiceIds,
			@PathVariable Long transactionId) {
		try {
			BankTransactionDetailsEntity updatedTxn = bankTarnsactionDetailsService.paymentMapping(invoiceIds,
					transactionId);
			if (updatedTxn != null) {
				return ResponseEntity.ok(updatedTxn);
			} else {
				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Mapping failed");
			}
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed: " + e.getMessage());
		}

	}

	@GetMapping("/getReconcileMappingDetails/{transactionId}")
	public List<ReconcileTransactionMappingDTO> getMappingDetails(@PathVariable Long transactionId) {
		return bankTarnsactionDetailsService.getMappingDetailsByTransactionId(transactionId);
	}

}
