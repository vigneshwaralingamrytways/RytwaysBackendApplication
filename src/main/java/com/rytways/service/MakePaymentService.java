package com.rytways.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.BankTransactionDetailsEntity;
import com.rytways.model.MakePaymentEntity;
import com.rytways.model.ManageExpenseEntity;
import com.rytways.model.PaymentDetailsEntity;
import com.rytways.repository.BankTransactionDetailsRepo;
import com.rytways.repository.InvoiceHeaderRepo;
import com.rytways.repository.MakePaymentRepo;
import com.rytways.repository.ManageExpenseRepo;
import com.rytways.repository.PaymentDetailsRepo;

@Service
public class MakePaymentService {

	@Autowired
	MakePaymentRepo makePaymentRepo;

	@Autowired
	PaymentDetailsService paymentDetailsService;
	@Autowired
	ManageExpenseRepo manageExpenseRepo;
	@Autowired
	PaymentDetailsRepo paymentDetailsRepo;
	@Autowired
	InvoiceHeaderRepo invoiceHeaderRepo;
	@Autowired
	BankTransactionDetailsRepo bankTransactionRepo;

	public Map<String, BigDecimal> getAllReceivableDetails(String type) {
		BigDecimal paymemntDetailsBalance = paymentDetailsRepo.getTotalBalanceByType(type) != null
				? paymentDetailsRepo.getTotalBalanceByType(type)
				: BigDecimal.ZERO;
		BigDecimal netTotal = paymentDetailsRepo.getTotalNetTotalByType(type) != null
				? paymentDetailsRepo.getTotalNetTotalByType(type)
				: BigDecimal.ZERO;
		BigDecimal totalReceived = makePaymentRepo.getTotalPaidAmountByType(type) != null
				? makePaymentRepo.getTotalPaidAmountByType(type)
				: BigDecimal.ZERO;
		BigDecimal totalTds = makePaymentRepo.getTotalTdsByType(type) != null ? makePaymentRepo.getTotalTdsByType(type)
				: BigDecimal.ZERO;
		Map<String, BigDecimal> summary = new HashMap<>();
		summary.put("totalTds", totalTds != null ? totalTds : BigDecimal.ZERO);
		summary.put("totalPaidAmount", totalReceived != null ? totalReceived : BigDecimal.ZERO);
		summary.put("totalBalanceAmount", netTotal.subtract(totalReceived));

		summary.put("netTotal", netTotal != null ? netTotal : BigDecimal.ZERO);
		summary.put("paymentDetailsBalance", paymemntDetailsBalance);

		return summary;
	}

	public List<MakePaymentEntity> getall() {
		return makePaymentRepo.findAll();
	}

	public List<MakePaymentEntity> getbyTransactionId(Long transactionId) {
		return makePaymentRepo.findByTransactionId(transactionId);
	}

	public MakePaymentEntity createsimple(MakePaymentEntity makePayment) {
		return makePaymentRepo.save(makePayment);
	}

	public List<MakePaymentEntity> getAllByType(String type) {
		return makePaymentRepo.findByPaymentType(type);

	}

	public List<MakePaymentEntity> getAllExpensePayments(Long referenceId) {
		return makePaymentRepo.findByReferenceIdAndPaymentType(referenceId, "EXPENSE");
	}

	public List<MakePaymentEntity> getAllPayment(Long headerId) {
		return makePaymentRepo.findByHeaderId(headerId);
	}

//	public List<MakePaymentEntity> getallByexpense(long expenseId) {
//		 return repo.findByExpenseId(expenseId);
//		
//	}
	private void updateStatusBasedOnBalance(ManageExpenseEntity exp) {
		BigDecimal amount = exp.getAmount() != null ? exp.getAmount() : BigDecimal.ZERO;
		BigDecimal balance = exp.getBalance() != null ? exp.getBalance() : amount;

		if (balance.compareTo(BigDecimal.ZERO) <= 0) {
			exp.setStatusId(40L); // Paid
		} else if (balance.compareTo(amount) >= 0) {
			exp.setStatusId(38L); // Not Paid
		} else {
			exp.setStatusId(39L); // Partially Paid
		}
		manageExpenseRepo.save(exp);
	}

	@Transactional
	public MakePaymentEntity create(MakePaymentEntity makePayment) {

		MakePaymentEntity savedPayment = makePayment;
		Long referenceId = makePayment.getHeaderId();
		String type = makePayment.getPaymentType();
		System.out.println("===refenid:" + referenceId);

		if (type == null) {
			return savedPayment;
		}

		if (type.equalsIgnoreCase("EXPENSE")) {

			ManageExpenseEntity expense = manageExpenseRepo.findById(referenceId)
					.orElseThrow(() -> new RuntimeException("Expense not found: " + referenceId));

			BigDecimal amount = savedPayment.getAmount() != null ? savedPayment.getAmount() : BigDecimal.ZERO;
			BigDecimal tds = savedPayment.getTds() != null ? savedPayment.getTds() : BigDecimal.ZERO;
			BigDecimal currentPaid = amount.add(tds);

			BigDecimal expenseAmount = expense.getAmount() != null ? expense.getAmount() : BigDecimal.ZERO;
			BigDecimal oldPaid = expense.getPaid() != null ? expense.getPaid() : BigDecimal.ZERO;

			BigDecimal newPaid = oldPaid.add(currentPaid);

			expense.setPaid(newPaid);
			expense.setBalance(expenseAmount.subtract(newPaid));
			updateStatusBasedOnBalance(expense);
			savedPayment.setPaidAmount(currentPaid);
			savedPayment.setBalanceAmount(expense.getBalance());
			savedPayment.setHeader(null);
			savedPayment.setHeaderId(null);
			savedPayment.setReferenceId(referenceId);
//			makePayment.setPaymentDate(LocalDate.now());
			BigDecimal alreadyPaid = calculateTotalPaid(referenceId, type);
			BigDecimal netTotal = expense.getAmount() != null ? expense.getAmount() : BigDecimal.ZERO;
			BigDecimal newTotalPaid = alreadyPaid.add(currentPaid);

			if (newTotalPaid.compareTo(netTotal) > 0) {
				throw new RuntimeException("paid amount is  more than balance amount");
			}

//			if (makePayment.getTransactionId() != null) {
//
//				BankTransactionDetailsEntity txn = bankTransactionRepo.findById(makePayment.getTransactionId())
//						.orElseThrow(() -> new RuntimeException("Bank transaction not found"));

//				BigDecimal bankBalance = BigDecimal.valueOf(txn.getBalanceAmount());

//				if (bankBalance.compareTo(currentPaid) < 0)
//					throw new RuntimeException("Insufficient bank balance");

//				txn.setBalanceAmount(bankBalance.subtract(currentPaid).doubleValue());
//				updateBankTransactionStatus(txn);
//				bankTransactionRepo.save(txn);

//				savedPayment.setPaymentDate(txn.getTransactionDate());
//			}

			manageExpenseRepo.save(expense);
			makePaymentRepo.save(savedPayment);

			return savedPayment;
		}

		else if (type.equalsIgnoreCase("PURCHASE") || type.equalsIgnoreCase("SALES")) {

//			BankTransactionDetailsEntity txn = bankTransactionRepo.findById(makePayment.getTransactionId())
//					.orElseThrow(() -> new RuntimeException("Bank transaction not found"));

			BigDecimal amount = makePayment.getAmount() != null ? makePayment.getAmount() : BigDecimal.ZERO;
			BigDecimal tds = makePayment.getTds() != null ? makePayment.getTds() : BigDecimal.ZERO;

			BigDecimal totalCurrentPayment = amount.add(tds);

//			makePayment.setPaymentDate(LocalDate.now());
			Optional<PaymentDetailsEntity> paymentDetailsOpt = paymentDetailsRepo
					.findByInvoiceHeader_InvoiceHeaderId(referenceId);
			PaymentDetailsEntity paymentDetails = paymentDetailsOpt.get();
			if (paymentDetails == null) {
				throw new RuntimeException("Payment details not found");
			}
			BigDecimal utilizedAmountOld = paymentDetails.getUtilizedAmount() != null
					? paymentDetails.getUtilizedAmount()
					: BigDecimal.ZERO;
			BigDecimal netTotal = paymentDetails.getNetTotal() != null ? paymentDetails.getNetTotal() : BigDecimal.ZERO;

			BigDecimal alreadyPaid = calculateTotalPaid(referenceId, type);

			BigDecimal newTotalPaid = alreadyPaid.add(totalCurrentPayment);

			if (newTotalPaid.compareTo(netTotal) > 0) {
				throw new RuntimeException("paid amount is  more than balance amount");
			}

			BigDecimal newBalance = netTotal.subtract(newTotalPaid);
//			if (newBalance.compareTo(BigDecimal.ZERO) < 0)
//				throw new RuntimeException("Invoice balance cannot be negative");

			makePayment.setCumulativePaidAmount(newTotalPaid);
			makePayment.setPaidAmount(totalCurrentPayment);
			makePayment.setBalanceAmount(newBalance);
//			makePayment.setNetTotal(netTotal);
			makePayment.setPaymentModeId(makePayment.getPaymentModeId());

			paymentDetails.setBalanceAmount(newBalance);
			paymentDetails.setUtilizedAmount(utilizedAmountOld.add(totalCurrentPayment));
//			paymentDetails.setAdvance(newTotalPaid);

			paymentDetailsRepo.save(paymentDetails);

			updateInvoiceStatus(paymentDetails);

			return makePaymentRepo.save(makePayment);
		}

		return savedPayment;
	}

	@Transactional
	public MakePaymentEntity updatePayment(Long id, MakePaymentEntity newPayment) {

		MakePaymentEntity payment = makePaymentRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("Payment not found"));

//	 
//
//		MakePaymentEntity savedPayment = newPayment;
		Long referenceId = newPayment.getHeaderId();
		String type = payment.getPaymentType();
		if (type.equalsIgnoreCase("EXPENSE")) {
			ManageExpenseEntity expense = manageExpenseRepo.findById(referenceId)
					.orElseThrow(() -> new RuntimeException("Expense not found: " + referenceId));

			BigDecimal newPaidAmt = (newPayment.getAmount() != null ? newPayment.getAmount() : BigDecimal.ZERO)
					.add(newPayment.getTds() != null ? newPayment.getTds() : BigDecimal.ZERO);

			BigDecimal oldPaidAmt = payment.getPaidAmount() != null ? payment.getPaidAmount() : BigDecimal.ZERO;
			BigDecimal diffAmount = newPaidAmt.subtract(oldPaidAmt).abs();

			BigDecimal currentExpensePaid = expense.getPaid() != null ? expense.getPaid() : BigDecimal.ZERO;
			BigDecimal currentExpenseBal = expense.getBalance() != null ? expense.getBalance() : BigDecimal.ZERO;

			if (newPaidAmt.compareTo(oldPaidAmt) > 0) {
				if (currentExpensePaid.add(diffAmount).compareTo(expense.getAmount()) > 0) {
					throw new RuntimeException("Paid amount is more than the total expense amount");
				}
				expense.setPaid(currentExpensePaid.add(diffAmount));
				expense.setBalance(currentExpenseBal.subtract(diffAmount));
			} else if (newPaidAmt.compareTo(oldPaidAmt) < 0) {
				expense.setPaid(currentExpensePaid.subtract(diffAmount));
				expense.setBalance(currentExpenseBal.add(diffAmount));
			}

			payment.setAmount(newPayment.getAmount());
			payment.setTds(newPayment.getTds());
			payment.setPaidAmount(newPaidAmt);
			payment.setBalanceAmount(expense.getBalance());
			payment.setRemark(newPayment.getRemark());
			payment.setPaymentDate(newPayment.getPaymentDate());

			updateStatusBasedOnBalance(expense);
			makePaymentRepo.save(payment);
		} else if (type.equalsIgnoreCase("PURCHASE") || type.equalsIgnoreCase("SALES")) {

			Optional<PaymentDetailsEntity> paymentDetailsOpt = paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(referenceId);
			PaymentDetailsEntity paymentDetails=paymentDetailsOpt.get();
			BigDecimal newPaidAmt = (newPayment.getAmount() != null ? newPayment.getAmount() : BigDecimal.ZERO)
					.add(newPayment.getTds() != null ? newPayment.getTds() : BigDecimal.ZERO);
			BigDecimal oldPaidAmt = payment.getPaidAmount() != null ? payment.getPaidAmount() : BigDecimal.ZERO;
			BigDecimal currentBalance = paymentDetails.getBalanceAmount() != null ? paymentDetails.getBalanceAmount()
					: BigDecimal.ZERO;
			BigDecimal currentUtilized = paymentDetails.getUtilizedAmount() != null ? paymentDetails.getUtilizedAmount()
					: BigDecimal.ZERO;
			BigDecimal oldMakePayBal = payment.getBalanceAmount() != null ? payment.getBalanceAmount()
					: BigDecimal.ZERO;

			if (newPaidAmt.compareTo(paymentDetails.getNetTotal()) > 0) {
				throw new RuntimeException("Paid Amount is greater than NetTotal");
			}

			BigDecimal diffAmount = newPaidAmt.subtract(oldPaidAmt).abs();
			BigDecimal oldCumlativeAmount = payment.getCumulativePaidAmount() != null
					? payment.getCumulativePaidAmount()
					: BigDecimal.ZERO;

			BankTransactionDetailsEntity bankTxn = payment.getBankTransaction();

			if (newPaidAmt.compareTo(oldPaidAmt) > 0) {
				payment.setCumulativePaidAmount(oldCumlativeAmount.add(diffAmount));
				payment.setBalanceAmount(oldMakePayBal.subtract(diffAmount));
				paymentDetails.setBalanceAmount(currentBalance.subtract(diffAmount));
				BigDecimal newUtilizedAmount = currentUtilized.add(diffAmount);
				if (newUtilizedAmount.compareTo(paymentDetails.getNetTotal()) > 0) {
					throw new RuntimeException("Paid amount is  more than balance Amount");
				}
				paymentDetails.setUtilizedAmount(newUtilizedAmount);

				if (bankTxn != null) {
					BigDecimal bankBalance = bankTxn.getBalanceAmount() != null ? bankTxn.getBalanceAmount()
							: BigDecimal.ZERO;
					bankTxn.setBalanceAmount(bankBalance.subtract(diffAmount));
					updateBankTransactionStatus(bankTxn);
					bankTransactionRepo.save(bankTxn);
				}
			} else {
				payment.setCumulativePaidAmount(oldCumlativeAmount.subtract(diffAmount));
				payment.setBalanceAmount(oldMakePayBal.add(diffAmount));
				paymentDetails.setBalanceAmount(currentBalance.add(diffAmount));
				BigDecimal newUtilizedAmount = currentUtilized.subtract(diffAmount);
				if (newUtilizedAmount.compareTo(paymentDetails.getNetTotal()) > 0) {
					throw new RuntimeException("Paid amount is  more than balance Amount");
				}
				paymentDetails.setUtilizedAmount(newUtilizedAmount);

				if (bankTxn != null) {
					BigDecimal bankBalance = bankTxn.getBalanceAmount() != null ? bankTxn.getBalanceAmount()
							: BigDecimal.ZERO;
					bankTxn.setBalanceAmount(bankBalance.add(diffAmount));
					updateBankTransactionStatus(bankTxn);
					bankTransactionRepo.save(bankTxn);
				}

			}

			payment.setAmount(newPayment.getAmount());
			payment.setTds(newPayment.getTds());
			payment.setPaidAmount(newPaidAmt);
			payment.setRemark(newPayment.getRemark());
			payment.setPaymentDate(newPayment.getPaymentDate());

			updateInvoiceStatus(paymentDetails);
			makePaymentRepo.save(payment);
			paymentDetailsRepo.save(paymentDetails);
		}

		return newPayment;

	}

	@Transactional
	public String deletePayment(Long paymentId) {
		System.out.println("comes for delete step 1");

		MakePaymentEntity payment = makePaymentRepo.findById(paymentId)
				.orElseThrow(() -> new RuntimeException("Payment not found with id: " + paymentId));

		BigDecimal paidAmount = payment.getPaidAmount() != null ? payment.getPaidAmount() : BigDecimal.ZERO;

		Long HeaderId = payment.getHeaderId();

		if ("SALES".equalsIgnoreCase(payment.getPaymentType())
				|| "PURCHASE".equalsIgnoreCase(payment.getPaymentType())) {
			System.out.println("comes for delete in sales if block");

			Optional<PaymentDetailsEntity >paymentDetailsOpt = paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(HeaderId);
			
			PaymentDetailsEntity paymentDetails=paymentDetailsOpt.get();
			BigDecimal paidamount = payment.getPaidAmount() != null ? payment.getPaidAmount() : BigDecimal.ZERO;
			BigDecimal cumAmount = payment.getCumulativePaidAmount() != null ? payment.getCumulativePaidAmount()
					: BigDecimal.ZERO;

			if (paymentDetails != null) {
				BigDecimal currentBalance = (paymentDetails.getBalanceAmount() != null)
						? paymentDetails.getBalanceAmount()
						: BigDecimal.ZERO;

				BigDecimal currentUtilized = (paymentDetails.getUtilizedAmount() != null)
						? paymentDetails.getUtilizedAmount()
						: BigDecimal.ZERO;

				paymentDetails.setBalanceAmount(currentBalance.add(paidamount));
				paymentDetails.setUtilizedAmount(currentUtilized.subtract(paidamount));

				payment.setCumulativePaidAmount(cumAmount.subtract(paidAmount));
				paymentDetailsRepo.save(paymentDetails);
				updateInvoiceStatus(paymentDetails);

			} else {
				System.out.println("paymentDetailsis null");
			}
			BankTransactionDetailsEntity bankTxn = payment.getBankTransaction();
			if (bankTxn != null) {
				bankTxn.setBalanceAmount(bankTxn.getBalanceAmount().add(paidamount));

				updateBankTransactionStatus(bankTxn);
				bankTransactionRepo.save(bankTxn);
			} else {
				System.out.println("bank txn is null");
			}
			payment.setBankTransaction(null);
			payment.setTransactionId(null);
			makePaymentRepo.saveAndFlush(payment);
			makePaymentRepo.delete(payment);

		} else if ("EXPENSE".equalsIgnoreCase(payment.getPaymentType())) {
			Long expenseId = payment.getReferenceId();
			ManageExpenseEntity expense = manageExpenseRepo.findById(expenseId)
					.orElseThrow(() -> new RuntimeException("Expense not found with id: " + expenseId));

			if (expense != null) {
				BigDecimal bal = expense.getBalance() != null ? expense.getBalance() : BigDecimal.ZERO;
				BigDecimal paid = expense.getPaid() != null ? expense.getPaid() : BigDecimal.ZERO;
				BigDecimal tds = payment.getTds() != null ? payment.getTds() : BigDecimal.ZERO;
				BigDecimal amount = payment.getAmount() != null ? payment.getAmount() : BigDecimal.ZERO;
				BigDecimal totalPaidAmount = tds.add(amount);

				BigDecimal totalPaidPaymentsAmount = makePaymentRepo.getTotalAmountPlusTdsByRefId(expenseId, "EXPENSE");

				expense.setPaid(paid.subtract(totalPaidAmount));

				expense.setBalance(bal.add(totalPaidAmount));
				updateStatusBasedOnBalance(expense);

				manageExpenseRepo.saveAndFlush(expense);
			}
			makePaymentRepo.delete(payment);
		}

		return "Payment deleted successfully for ID: " + paymentId;
	}

	private void updateInvoiceStatus(PaymentDetailsEntity payment) {
		Long statusId = payment.getInvoiceHeader().getStatusId();
		BigDecimal balance = payment.getBalanceAmount();
		BigDecimal netTotal = payment.getNetTotal();
		if (payment != null) {
//			 25 P.class.26p.27nop
			if (balance.compareTo(BigDecimal.ZERO) == 0) {
				statusId = 25L;// Paid;

			} else if (balance.compareTo(netTotal) < 0 && balance != BigDecimal.ZERO) {
				statusId = 26L;// Partly Paid

			} else {
				statusId = 27L;// not Paid
			}

			payment.getInvoiceHeader().setStatusId(statusId);
			invoiceHeaderRepo.save(payment.getInvoiceHeader());
		}
	}// public String deletePayment(Long paymentId) {
////		MakePaymentEntity payment = repo.findByReferenceId(id)
////				.orElseThrow(() -> new RuntimeException("Payment not found with tis id: " + id));
////
////		if (payment.getPaymentType().equals("SALES")) {
////			repo.deleteById(id);
////		} else {
////			return "payment type is Not SALES";
////		}
//// repo.deleteb
//
//		MakePaymentEntity payment = makePaymentRepo.findById(paymentId)
//				.orElseThrow(() -> new RuntimeException("Payment not found with tis id: " + paymentId));
//		makePaymentRepo.deleteById(paymentId);
//
//		BigDecimal paidAmount = payment.getPaidAmount() != null ? payment.getPaidAmount() : BigDecimal.ZERO;
//
//		Long referenceId = payment.getReferenceId();
//		String type = payment.getPaymentType();
//
//		if (payment.getTransactionId() != null) {
//			BankTransactionDetailsEntity txn = bankTransactionRepo.findById(payment.getTransactionId())
//					.orElseThrow(() -> new RuntimeException("Bank transaction not found"));
//
//			BigDecimal bankBalance = BigDecimal.valueOf(txn.getBalanceAmount() != null ? txn.getBalanceAmount() : 0.0);
//
//			txn.setBalanceAmount(bankBalance.add(paidAmount).doubleValue());
//			bankTransactionRepo.save(txn);
//		}
//		makePaymentRepo.delete(payment);
//		if ("SALES".equalsIgnoreCase(type) || "PURCHASE".equalsIgnoreCase(type)) {
//
//			PaymentDetailsEntity paymentDetails = paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(referenceId);
//			BigDecimal netTotal = paymentDetails.getNetTotal();
//			BigDecimal totalPaid = calculateTotalPaid(referenceId, type);
//			BigDecimal balance = netTotal.subtract(totalPaid);
//			paymentDetails.setBalanceAmount(paymentDetails.getBalanceAmount().add(paidAmount));
//			paymentDetails.setAdvance(paymentDetails.getAdvance().subtract(paidAmount));
//
//			paymentDetailsRepo.save(paymentDetails);
//
//			InvoiceHeaderEntity header = invoiceHeaderRepo.findById(referenceId).orElse(null);
//			if (header != null) {
//				long statusId = balance.compareTo(BigDecimal.ZERO) == 0 ? 14L : 15L;
//				StatusMaster status = new StatusMaster();
//				status.setStatusId(statusId);
//				header.setStatus(status);
//				header.setStatusId(statusId);
//				invoiceHeaderRepo.save(header);
//			}
//		}
//		if ("EXPENSE".equalsIgnoreCase(type)) {
//			ManageExpenseEntity expense = manageExpenseRepo.findById(referenceId).orElse(null);
//			if (expense != null) {
//				BigDecimal expenseTotal = expense.getAmount();
//				BigDecimal expensePaid = calculateTotalPaid(referenceId, type);
//
//				expense.setPaid(expensePaid);
//				expense.setBalance(expenseTotal.subtract(expensePaid));
//				manageExpenseRepo.save(expense);
//			}
//		}
//
//		return "Payment is deleted Id " + paymentId;
//	}

//	public void calcultaeSummary(Long headerID) {
//		InvoiceHeaderEntity header = invoiceHeaderRepo.findById(headerID)
//				.orElseThrow(() -> new RuntimeException("Header not found"));
//		String supplierStateName = header.getSupplier().getState().getStateName();
////		header.
//
//		List<InvoiceDetailsEntity> AllInvoiceDetails = header.getInvoiceDetails();
//		List<InvoiceDetailsEntity> items = invoiceDetailsRepo.findByInvoiceHeaderId(headerID);
//
//		BigDecimal grossAmount = BigDecimal.ZERO;
//		BigDecimal cgst = BigDecimal.ZERO;
//		BigDecimal sgst = BigDecimal.ZERO;
//		BigDecimal igst = BigDecimal.ZERO;
////		BigDecimal totalGst = BigDecimal.ZERO;
////		BigDecimal advance = BigDecimal.ZERO;
////		BigDecimal balance = BigDecimal.ZERO;
////		BigDecimal netTotal = BigDecimal.ZERO;
//
//		Boolean isSameState = false;
//
//		if (supplierStateName.equalsIgnoreCase("tamilnadu") || supplierStateName.equalsIgnoreCase("tn")) {
//			isSameState = true;
//		}
//		
//
//		for (InvoiceDetailsEntity invoiceDetail : AllInvoiceDetails) {
//			BigDecimal amount = invoiceDetail.getAmount();
//			Long quantity = invoiceDetail.getQuantity();
//			Double taxPercentage = invoiceDetail.getTax();
////			BigDecimal netTotal = invoiceDetail.getNetTotal();
//
////			grossAmount=quantity*amount;
//
//			BigDecimal oneItemGrossTotal = amount.multiply(BigDecimal.valueOf(quantity));
//			
//
//		}
//
//	}
//

	private BigDecimal calculateTotalPaid(Long referenceId, String paymentType) {
		List<MakePaymentEntity> payments;
		if ("EXPENSE".equalsIgnoreCase(paymentType)) {
			payments = makePaymentRepo.findByReferenceIdAndPaymentType(referenceId, paymentType);
		} else {
			payments = makePaymentRepo.findByHeaderIdAndPaymentType(referenceId, paymentType);

		}
		BigDecimal totalPaid = BigDecimal.ZERO;

		for (MakePaymentEntity payment : payments) {
			BigDecimal amt = payment.getAmount() != null ? payment.getAmount() : BigDecimal.ZERO;
			BigDecimal tds = payment.getTds() != null ? payment.getTds() : BigDecimal.ZERO;

			totalPaid = totalPaid.add(amt).add(tds);
		}

		return totalPaid;
	}

	private void updateBankTransactionStatus(BankTransactionDetailsEntity txn) {
		BigDecimal amount = txn.getAmount() != null ? txn.getAmount() : BigDecimal.ZERO;
		BigDecimal balance = txn.getBalanceAmount() != null ? txn.getBalanceAmount() : BigDecimal.ZERO;

		if (amount.compareTo(balance) > 0 && balance != BigDecimal.ZERO) {
			txn.setStatusId(30L);// Partial
		} else if (balance.compareTo(BigDecimal.ZERO) == 0) {
			txn.setStatusId(29L); //
		} else {
			txn.setStatusId(31L);
		}

		bankTransactionRepo.save(txn);
	}
}
