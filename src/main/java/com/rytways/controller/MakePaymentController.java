package com.rytways.controller;

import java.math.BigDecimal;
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

import com.rytways.model.MakePaymentEntity;
import com.rytways.model.ManageCustomerEntity;
import com.rytways.service.MakePaymentService;

@RequestMapping("/makePayment")
@RestController
public class MakePaymentController {

	@Autowired
	private MakePaymentService service;

	@GetMapping("/summary/{type}")
	public ResponseEntity<Map<String, BigDecimal>> getSummary(@PathVariable String type) {
		return ResponseEntity.ok(service.getAllReceivableDetails(type));

	}

	@GetMapping("/getAll")
	public List<MakePaymentEntity> getall() {
		return service.getall();
	}

	@GetMapping("/getAll/{paymentType}")
	public List<MakePaymentEntity> getallBytype(@PathVariable String paymentType) {
		return service.getAllByType(paymentType);
	}

	@GetMapping("/getAllExpensePayments/{referenceId}")
	public List<MakePaymentEntity> getallExpensePayments(@PathVariable Long referenceId) {
		return service.getAllExpensePayments(referenceId);
	}

	@GetMapping("/getByTransaction/{transactionId}")
	public List<MakePaymentEntity> getByTransactionId(@PathVariable Long transactionId) {
		return service.getbyTransactionId(transactionId);
	}

	@GetMapping("/getAllByHeader/{headerId}")
	public List<MakePaymentEntity> getallPayment(@PathVariable Long headerId) {
		return service.getAllPayment(headerId);
	}

//	@GetMapping("/byExpense/getall/{expenseId}")
//	public List<MakePaymentEntity> byExpenseGetall(@PathVariable long expenseId) {
//		return service.getallByexpense(expenseId);
//	}

	@PostMapping("/create")
	public ResponseEntity<MakePaymentEntity> create(@RequestBody MakePaymentEntity makePayment) {
		return new ResponseEntity<>(service.create(makePayment), HttpStatus.OK);
	}

	@PostMapping("/createSample")
	public MakePaymentEntity createSample(@RequestBody MakePaymentEntity makePayment) {

		return service.createsimple(makePayment);
	}

	@PutMapping("/update/{paymentId}")
	public MakePaymentEntity UpdatePayment(@PathVariable Long paymentId, @RequestBody MakePaymentEntity NewPayment) {
		return service.updatePayment(paymentId, NewPayment);
	}

//	@DeleteMapping("deleteExpense/{id}")
//	public String deleteExpensePayment(@PathVariable Long id) {
//		return service.delete(id);
//	}

	@DeleteMapping("/delete/{id}")
	public String deletePayment(@PathVariable Long id) {
		return service.deletePayment(id);
	}
}
