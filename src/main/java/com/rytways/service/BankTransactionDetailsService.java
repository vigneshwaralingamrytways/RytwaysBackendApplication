package com.rytways.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.dto.ReconcileTransactionMappingDTO;
import com.rytways.model.BankTransactionDetailsEntity;
import com.rytways.model.InvoiceHeaderEntity;
import com.rytways.model.MakePaymentEntity;
import com.rytways.model.ManageExpenseEntity;
import com.rytways.repository.BankTransactionDetailsRepo;
import com.rytways.repository.InvoiceHeaderRepo;
import com.rytways.repository.MakePaymentRepo;
import com.rytways.repository.ManageExpenseRepo;

@Service
public class BankTransactionDetailsService {

	@Autowired
	BankTransactionDetailsRepo bankTarnsactionDetailsRepo;

	@Autowired
	InvoiceHeaderRepo invoiceHeaderRepo;

	@Autowired
	ManageExpenseRepo manageExpenseRepo;

	@Autowired
	MakePaymentRepo makePaymentRepo;

	private String getFinancialYearPrefix() {
		LocalDate today = LocalDate.now();
		int month = today.getMonthValue();
		int year = today.getYear();
		if (month >= 4) {
			return String.valueOf(year).substring(2) + String.valueOf(year + 1).substring(2);
		} else {
			return String.valueOf(year - 1).substring(2) + String.valueOf(year).substring(2);
		}
	}

	@Transactional
	public BankTransactionDetailsEntity createTranaction(BankTransactionDetailsEntity bankTransactionDetailsEntity) {

		String yearPrefix = getFinancialYearPrefix();
		String lastVoucher = bankTarnsactionDetailsRepo.findMaxVoucherNo(yearPrefix);
		Long nextSerialNo = 1L;

		if (lastVoucher != null && lastVoucher.length() >= 4) {
			try {
				String lastFourDigits = lastVoucher.substring(lastVoucher.length() - 4);
				nextSerialNo = Long.parseLong(lastFourDigits) + 1;
			} catch (NumberFormatException e) {
				nextSerialNo = 1L;
			}
		}

		bankTransactionDetailsEntity.setVoucherNo(generateVoucherNo(nextSerialNo));
		bankTransactionDetailsEntity
				.setTotalAmount(bankTransactionDetailsEntity.getAmount().add(bankTransactionDetailsEntity.getTds()));
		bankTransactionDetailsEntity.setBalanceAmount(bankTransactionDetailsEntity.getAmount().add(bankTransactionDetailsEntity.getTds()));

		return bankTarnsactionDetailsRepo.save(bankTransactionDetailsEntity);
	}

	public static String generateVoucherNo(Long currentSerialNo) {
		LocalDate today = LocalDate.now();
		int currentMonth = today.getMonthValue();
		int currentYear = today.getYear();

		String financialYear;
		if (currentMonth >= 4) {
			financialYear = String.valueOf(currentYear).substring(2) + String.valueOf(currentYear + 1).substring(2);
		} else {
			financialYear = String.valueOf(currentYear - 1).substring(2) + String.valueOf(currentYear).substring(2);
		}
		String serialNoStr = String.format("%03d", currentSerialNo);
		return financialYear + serialNoStr;
	}

	public List<BankTransactionDetailsEntity> getAllTransaction() {
		return bankTarnsactionDetailsRepo.findAll();
	}

	@Transactional
    public BankTransactionDetailsEntity paymentMapping(List<Long> invoiceHeaderIDs, Long transactionId) {
        ArrayList<InvoiceHeaderEntity> invoices = new ArrayList<>();
        for (Long invoiceHeaderId : invoiceHeaderIDs) {
            invoices.add(invoiceHeaderRepo.findByInvoiceHeaderId(invoiceHeaderId));
        }

        invoices.sort((a, b) -> a.getInvoiceDate().compareTo(b.getInvoiceDate()));

        BankTransactionDetailsEntity transaction = bankTarnsactionDetailsRepo.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction Not Found"));

        BigDecimal runningCumulative = makePaymentRepo.findTotalPaidByTransactionId(transactionId);
        runningCumulative = runningCumulative != null ? runningCumulative : BigDecimal.ZERO;

        for (InvoiceHeaderEntity invHeader : invoices) {
            BigDecimal bankBalanceAmount = (transaction.getBalanceAmount() != null) ? transaction.getBalanceAmount() : BigDecimal.ZERO;
            BigDecimal invBalanceAmount = (invHeader.getPaymentDetails() != null && invHeader.getPaymentDetails().getBalanceAmount() != null)
                            ? invHeader.getPaymentDetails().getBalanceAmount() : BigDecimal.ZERO;

            if (bankBalanceAmount.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            MakePaymentEntity makePayment = new MakePaymentEntity();
            makePayment.setTransactionId(transactionId);
            makePayment.setTds(BigDecimal.ZERO);
            makePayment.setPaymentMode(transaction.getPaymentMode());
            makePayment.setPaymentModeId(transaction.getPaymentModeId());
            makePayment.setPaymentDate(transaction.getTransactionDate());
            makePayment.setHeader(invHeader);
            makePayment.setHeaderId(invHeader.getInvoiceHeaderId());

            if (invHeader.getTypeOfInvoiceHeader().equalsIgnoreCase("SALES")) {
                makePayment.setPaymentType(transaction.getPaymentType());
            } else {
                makePayment.setPaymentType("-");
            }

            String voucherNo = (transaction.getVoucherNo() != null) ? transaction.getVoucherNo() : "none";

            if (bankBalanceAmount.compareTo(invBalanceAmount) >= 0) {
                makePayment.setAmount(invBalanceAmount);
                makePayment.setPaidAmount(invBalanceAmount);
                runningCumulative = runningCumulative.add(makePayment.getPaidAmount());
                makePayment.setCumulativePaidAmount(runningCumulative);
                makePayment.setRemark("Fully Paid From Voucher No: " + voucherNo);

                transaction.setBalanceAmount(bankBalanceAmount.subtract(invBalanceAmount));
                makePayment.setBalanceAmount(BigDecimal.ZERO);
                invHeader.getPaymentDetails().setBalanceAmount(BigDecimal.ZERO);
                invHeader.getPaymentDetails().setUtilizedAmount(invBalanceAmount);
                invHeader.setStatusId(25L);
            } else {
                makePayment.setAmount(bankBalanceAmount);
                makePayment.setPaidAmount(bankBalanceAmount);
                makePayment.setRemark("Partially Paid From Voucher No: " + voucherNo);
                makePayment.setBalanceAmount(invBalanceAmount.subtract(bankBalanceAmount));
                runningCumulative = runningCumulative.add(makePayment.getPaidAmount());
                makePayment.setCumulativePaidAmount(runningCumulative);
                
                invHeader.getPaymentDetails().setBalanceAmount(invBalanceAmount.subtract(bankBalanceAmount));
                invHeader.getPaymentDetails().setUtilizedAmount(bankBalanceAmount);
                invHeader.setStatusId(26L);
                transaction.setBalanceAmount(BigDecimal.ZERO);
            }

            makePaymentRepo.save(makePayment);
            invoiceHeaderRepo.save(invHeader);

            if (transaction.getBalanceAmount().compareTo(BigDecimal.ZERO) == 0) {
                break;
            }
        }

        updateTransactionStatus(transaction);
        return bankTarnsactionDetailsRepo.save(transaction);
    }

	private void updateTransactionStatus(BankTransactionDetailsEntity transaction) {
		BigDecimal finalBalance = (transaction.getBalanceAmount() != null) ? transaction.getBalanceAmount()
				: BigDecimal.ZERO;
		BigDecimal totalAmount = (transaction.getTotalAmount() != null) ? transaction.getTotalAmount()
				: BigDecimal.ZERO;

		if (finalBalance.compareTo(BigDecimal.ZERO) == 0) {
			transaction.setStatusId(29L); // MAPPED
		} else if (finalBalance.compareTo(totalAmount) == 0) {
			transaction.setStatusId(31L); // NOT MAPPED
		} else {
			transaction.setStatusId(30L); // PARTIALLY MAPPED
		}
	}

	public List<ReconcileTransactionMappingDTO> getMappingDetailsByTransactionId(Long transactionId) {
		// Direct-ah MakePaymentRepo-la irunthu antha transactionId-ku ulla details
		// edukkurom
		List<MakePaymentEntity> payments = makePaymentRepo.findByTransactionId(transactionId);
		List<ReconcileTransactionMappingDTO> resultList = new ArrayList<>();

		for (MakePaymentEntity p : payments) {
			ReconcileTransactionMappingDTO dto = new ReconcileTransactionMappingDTO();
			dto.setTransactionId(transactionId);
			dto.setAmountUtilized(p.getPaidAmount());
			dto.setMappedDate(p.getPaymentDate() != null ? p.getPaymentDate() : LocalDate.now());

			if (p.getHeader() != null) {
				dto.setInvoiceNo(p.getHeader().getInvoiceNo());
				dto.setReferenceType(p.getHeader().getTypeOfInvoiceHeader());
			}

			resultList.add(dto);
		}
		return resultList;
	}
}