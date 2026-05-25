package com.rytways.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ManageExpenseEntity;
import com.rytways.repository.ManageExpenseRepo;

@Service
public class ManageExpenseService {

	@Autowired
	ManageExpenseRepo repo;
	@Autowired
	MakePaymentService makePaymentService;

	public BigDecimal getTotalExpenseAmount() {
		return repo.getTotalExpenseAmount();
	}

	public ManageExpenseEntity create(ManageExpenseEntity exp) {

//		exp.setBalance(exp.getAmount().subtract(exp.getPaid()));
		exp.setBalance((exp.getAmount() != null ? exp.getAmount() : BigDecimal.ZERO)
				.subtract(exp.getPaid() != null ? exp.getPaid() : BigDecimal.ZERO));
		exp.setPaid((exp.getAmount() != null ? exp.getAmount() : BigDecimal.ZERO)
				.subtract(exp.getBalance() != null ? exp.getBalance() : BigDecimal.ZERO));
		return repo.save(exp);
	}

	public List<ManageExpenseEntity> getall() {
		return repo.findAll();
	}

	public void deleteExpense(Long id) {
		repo.deleteById(id);
	}

	public ManageExpenseEntity updateExpense(Long expenseId, ManageExpenseEntity req) {

		ManageExpenseEntity expense = repo.findById(expenseId)
				.orElseThrow(() -> new RuntimeException("Expense not found"));

		expense.setExpenseDate(req.getExpenseDate());
		expense.setExpenseDesc(req.getExpenseDesc());
		expense.setExpenseCatagoryId(req.getExpenseCatagoryId());
		expense.setExpenseSubCatagoryId(req.getExpenseSubCatagoryId());
		expense.setAmount(req.getAmount());
		expense.setPaid(req.getPaid());

		if (req.getAmount() != null && req.getPaid() != null) {
			expense.setBalance(req.getAmount().subtract(req.getPaid()));
		}

		return repo.save(expense);
	}

//	public Map<Long, List<MakePaymentEntity>> getall () {
//		Map<Long, List<MakePaymentEntity>> map = new HashMap<>();
//
////		makePaymentService.getAllPayment(null, null)
//
//		Long expenseId;
//		List<ManageExpenseEntity> expenses=repo.findAll();
//		for(ManageExpenseEntity expense:expenses) {
//			expenseId=expense.getExpenseId();
//			 List<MakePaymentEntity> payments =makePaymentService.getAllPayment(expenseId, "EXPENSE");
//				map.put(expenseId, payments);
//		}
//		
//		
//		
//		 return map;
//	}

	public void delete(long id) {
		repo.deleteById(id);
	}

	public ByteArrayInputStream generateExpenseExcel() throws IOException {
		List<ManageExpenseEntity> expenseList = repo.findAll();

		try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

			Sheet sheet = workbook.createSheet("Expense Report");

			String[] columns = { "S.No", "Date", "Description", "Category", "Sub Category", "Amount", "Paid",
					"Balance" };

			Row headerRow = sheet.createRow(0);
			for (int i = 0; i < columns.length; i++) {
				headerRow.createCell(i).setCellValue(columns[i]);
			}

			int rowIdx = 1;
			int sNo = 1;

			double totalAmount = 0;
			double totalPaid = 0;
			double totalBalance = 0;

			for (ManageExpenseEntity expense : expenseList) {
				Row row = sheet.createRow(rowIdx++);

				row.createCell(0).setCellValue(sNo++);
				row.createCell(1)
						.setCellValue(expense.getExpenseDate() != null ? expense.getExpenseDate().toString() : "");
				row.createCell(2).setCellValue(expense.getExpenseDesc());

				String categoryName = expense.getExpenseCatagory() != null
						? expense.getExpenseCatagory().getExpenseCatagory()
						: "";
				row.createCell(3).setCellValue(categoryName);

				String subCategoryName = expense.getExpenseSubCatagory() != null
						? expense.getExpenseSubCatagory().getExpenseSubCatagory()
						: "";
				row.createCell(4).setCellValue(subCategoryName);

				double amount = expense.getAmount() != null ? expense.getAmount().doubleValue() : 0.0;
				double paid = expense.getPaid() != null ? expense.getPaid().doubleValue() : 0.0;
				double balance = expense.getBalance() != null ? expense.getBalance().doubleValue() : 0.0;

				row.createCell(5).setCellValue(amount);
				row.createCell(6).setCellValue(paid);
				row.createCell(7).setCellValue(balance);

				totalAmount += amount;
				totalPaid += paid;
				totalBalance += balance;
			}

			Row totalRow = sheet.createRow(rowIdx);
			totalRow.createCell(4).setCellValue("Total");
			totalRow.createCell(5).setCellValue(totalAmount);
			totalRow.createCell(6).setCellValue(totalPaid);
			totalRow.createCell(7).setCellValue(totalBalance);

			workbook.write(out);
			return new ByteArrayInputStream(out.toByteArray());
		}
	}

}
