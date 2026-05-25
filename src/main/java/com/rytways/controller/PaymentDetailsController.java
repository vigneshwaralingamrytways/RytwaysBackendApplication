package com.rytways.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.PaymentDetailsEntity;
import com.rytways.service.PaymentDetailsService;

@RestController
@RequestMapping("/paymentDetails")
public class PaymentDetailsController {

	@Autowired
	private PaymentDetailsService paymentDetailsService;

	@PostMapping("/create/{headerId}")
	public ResponseEntity<PaymentDetailsEntity> createPaymentDetails(@PathVariable Long headerId,
			@RequestBody PaymentDetailsEntity paymentDetails) {

		return new ResponseEntity<>(paymentDetailsService.createPaymentDetails(paymentDetails, headerId),
				HttpStatus.OK);
	}

	@GetMapping("/summary/{headerId}")
	public ResponseEntity<Map<String, Object>> getPaymentSummary(@PathVariable Long headerId) {
//		return ResponseEntity.ok(paymentDetailsService.calculateSummaryPreview(headerId));
		return ResponseEntity.ok(paymentDetailsService.calculateSummaryPreview(headerId));

	}

	@GetMapping("/getAll")
	public ResponseEntity<List<PaymentDetailsEntity>> getAllPaymentDetails() {

		return new ResponseEntity<>(paymentDetailsService.getAllPaymentDetails(), HttpStatus.OK);
	}

	@GetMapping("/getPaymentDetail/{id}")
	public ResponseEntity<PaymentDetailsEntity> getPaymentDetailsById(@PathVariable Long id) {

		return new ResponseEntity<>(paymentDetailsService.getPaymentDetailsById(id), HttpStatus.OK);
	}

	@PutMapping("/update/{id}")
	public ResponseEntity<PaymentDetailsEntity> updatePaymentDetails(@PathVariable Long id,
			@RequestBody PaymentDetailsEntity paymentDetails) {

		return new ResponseEntity<>(paymentDetailsService.updatePaymentDetails(id, paymentDetails), HttpStatus.OK);
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<String> deletePaymentDetails(@PathVariable Long id) {

		return new ResponseEntity<>(paymentDetailsService.deletePaymentDetails(id), HttpStatus.OK);
	}

	@GetMapping("/byHeader/{headerId}")
	public ResponseEntity<PaymentDetailsEntity> getPaymentByHeader(@PathVariable Long headerId) {

		PaymentDetailsEntity payment = paymentDetailsService.calculateSummary(headerId);

		return new ResponseEntity<>(payment, HttpStatus.OK);
	}
}
