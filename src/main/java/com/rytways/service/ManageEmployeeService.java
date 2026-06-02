package com.rytways.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.rytways.helper.NumberToWords;
import com.rytways.model.AssignSalaryStructureEntity;
import com.rytways.model.DepartmentMaster;
import com.rytways.model.ManageEmployeeEntity;
import com.rytways.model.MarkAttendenceEntity;
import com.rytways.model.Users;
import com.rytways.repository.AssignSalaryStructureRepo;
import com.rytways.repository.DepartRepository;
import com.rytways.repository.ManageEmployeeRepo;
import com.rytways.repository.MarkAttendenceRepo;
import com.rytways.repository.UserRepository;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;

@Service
public class ManageEmployeeService {

	@Autowired
	ManageEmployeeRepo repo;
	@Autowired
	private MarkAttendenceRepo attendanceRepo;
	@Autowired
	private AssignSalaryStructureRepo salaryAssignRepo;
	@Autowired
	private UserRepository userRepo;

	@Value("${upload.path}")
	private String uploadPath;
	@Autowired
	private NumberToWords numberToWords;
//	@Autowired
//	private BCryptPasswordEncoder passwordEncoder;
	@Autowired
	private UserService userService;
	@Autowired
	MarkAttendenceRepo attendenceRepo;
	@Autowired
	DepartRepository departmentRepo;

	@Transactional
	public ManageEmployeeEntity create(ManageEmployeeEntity employee) {
		if (employee.getEmployeeId() != 0) {

			ManageEmployeeEntity existing = repo.findById(employee.getEmployeeId()).orElse(null);

			if (existing != null) {

				if (!existing.getRoleId().equals(employee.getRoleId())) {
					employee.setAssignedSalary(false);
				}
			}
		}

		Optional<Users> existingUser = userRepo.findByEmail(employee.getOfficialEmailId());
		if (existingUser.isPresent()) {
			throw new RuntimeException("Email ID '" + employee.getOfficialEmailId() + "' is already registered!");
		}
		if (!existingUser.isPresent()) {
			Users newUser = new Users();
			newUser.setUserName(employee.getOfficialEmailId());
			newUser.setEmail(employee.getOfficialEmailId());
			newUser.setPersonName(employee.getEmployeeName());
			newUser.setPhoneNo(employee.getMobileNo());
			newUser.setDepartmentId(Long.valueOf(employee.getDepartmentId()));
			newUser.setRoleId(2L);
			if (employee.getPassword() != null && !employee.getPassword().isEmpty()) {
				newUser.setPassword(employee.getPassword());
			} else {
				newUser.setPassword("Rytways@123");
			}
			userService.saveCustomer(newUser);
			userRepo.save(newUser);
		}
		ManageEmployeeEntity savedEmployee = repo.save(employee);
////	employeeentity saved=	repo.save(employee)
//		Optional<DepartmentMaster> dept = departmentRepo.findById(savedEmployee.getDepartment().getDepartmentId());
////		departmentmaster depmater=	findby()
//		savedEmployee.setDepartment(dept.get());
////		saved.setdept(dep)
		return savedEmployee;

	}

	@Transactional
	public ManageEmployeeEntity update(ManageEmployeeEntity employee) {

		ManageEmployeeEntity existing = repo.findById(employee.getEmployeeId())
				.orElseThrow(() -> new RuntimeException("Employee not found"));
		String oldEmail = existing.getOfficialEmailId();

		if (!existing.getRoleId().equals(employee.getRoleId())) {
			existing.setAssignedSalary(false);
		}
		existing.setEmployeeName(employee.getEmployeeName());
		existing.setEmployeeCode(employee.getEmployeeCode());
		existing.setMobileNo(employee.getMobileNo());
		existing.setOfficialEmailId(employee.getOfficialEmailId());
		existing.setDepartmentId(employee.getDepartmentId());
		existing.setRoleId(employee.getRoleId());
		existing.setDesignation(employee.getDesignation());
		existing.setCity(employee.getCity());
		Optional<Users> userOpt = userRepo.findByEmail(oldEmail);

		if (userOpt.isPresent()) {

			Users user = userOpt.get();
			user.setUserName(employee.getOfficialEmailId());
			user.setEmail(employee.getOfficialEmailId());
			user.setPersonName(employee.getEmployeeName());
			user.setPhoneNo(employee.getMobileNo());
			user.setDepartmentId(Long.valueOf(employee.getDepartmentId()));
//			user.setRoleId(employee.getEmpRoleId());

			if (employee.getPassword() != null && !employee.getPassword().isEmpty()) {
				BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
				user.setPassword(encoder.encode(employee.getPassword()));
			}

			userRepo.save(user);
		}
		return repo.save(existing);
	}

	public List<ManageEmployeeEntity> getall() {
		return repo.findAll();
	}

	@Transactional
	public void delete(long employeeId) {

		ManageEmployeeEntity emp = repo.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found with id: " + employeeId));
		String userName = emp.getOfficialEmailId();
		Optional<Users> user = userRepo.findByUserName(userName);
		// 3. Delete the user ONLY if they exist
		if (user.isPresent()) {
			userRepo.delete(user.get());
		} else {
			throw new RuntimeException("user not not found with userName: " + userName);
		}

//		userRepo.deleteById(user.get().getUserId());

		repo.deleteById(employeeId);
	}

	public List<MarkAttendenceEntity> getAttendenceOfEmp(String personName) {

//		Users user = userRepo.findUserByPersonName(personName);
//		if (user == null) {
//			System.out.println("LOG: personName " + personName);
//			return new ArrayList<>();
//		}
//		String email = user.getEmail();
		ManageEmployeeEntity emp = repo.findByEmployeeName(personName);
		if (emp == null) {
			System.out.println("Employee not found for personName: " + personName);
			System.out.println("Employee not found : " + emp);
			return new ArrayList<>();
		}
		List<MarkAttendenceEntity> atendenceList = attendenceRepo.findByEmployeeEmployeeId(emp.getEmployeeId());

		return atendenceList;
	}

	public Map<String, Object> calculateMonthlySalary(Long employeeId, LocalDate inputDate) {

		if (inputDate == null) {
			throw new IllegalArgumentException("Input date cannot be null");
		}
		ManageEmployeeEntity emp = repo.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found with id: " + employeeId));
		LocalDate startDate = inputDate.withDayOfMonth(1);
		LocalDate endDate = inputDate.withDayOfMonth(inputDate.lengthOfMonth());

		List<MarkAttendenceEntity> attendanceList = attendanceRepo
				.findByEmployee_EmployeeIdAndMarkAttendanceDateBetween(employeeId, startDate, endDate);
		int totalDaysInMonth = inputDate.lengthOfMonth();

		long totalPresent = 0;
		long totalHalfDay = 0;
		long totalAbsent = 0;
		long totalLeave = 0;
		if (attendanceList != null) {
			for (MarkAttendenceEntity att : attendanceList) {
				String status = att.getAttendanceType().getAttendenceTypeName().toUpperCase();
				if (status.contains("PRESENT"))
					totalPresent++;
				else if (status.contains("HALF"))
					totalHalfDay++;
				else if (status.contains("ABSENT"))
					totalAbsent++;
				else if (status.contains("LEAVE"))
					totalLeave++;
			}
		}

		double totalPayableDays = totalPresent + (totalHalfDay * 0.5);
		double totalNonPayableDays = totalAbsent + totalLeave + (totalHalfDay * 0.5);

		List<AssignSalaryStructureEntity> salaryStructure = salaryAssignRepo.findByEmployee_EmployeeId(employeeId);
		List<Map<String, Object>> earnings = new ArrayList<>();
		List<Map<String, Object>> deductions = new ArrayList<>();
		double totalEarnings = 0;
		double totalDeductions = 0;
		if (salaryStructure != null) {
			for (AssignSalaryStructureEntity structure : salaryStructure) {
				if (structure == null || structure.getSalaryDefine() == null) {
					continue;
				}
				Map<String, Object> component = new HashMap<>();

//				String type = structure.getSalaryDefine().getComponentType().getComponentType().toUpperCase();
				String type = "";
				if (structure.getSalaryDefine().getComponentType() != null
						&& structure.getSalaryDefine().getComponentType().getComponentType() != null) {
					type = structure.getSalaryDefine().getComponentType().getComponentType().toUpperCase();
				}
				String name = structure.getSalaryDefine().getComponentName() != null
						? structure.getSalaryDefine().getComponentName()
						: "N/A";
				Double value = structure.getCurrentComponentValue() != null ? structure.getCurrentComponentValue()
						: 0.0;
//			(Value / Total Days in Month) * Worked Days

				Double finalValue = (totalDaysInMonth > 0) ? (value / totalDaysInMonth * totalPayableDays) : 0.0;
				component.put("name", name);
				component.put("value", String.format("%.2f", finalValue));

				if (type.equals("EARNING")) {
					earnings.add(component);
					totalEarnings += finalValue;
				} else if (type.equals("DEDUCTION")) {
					deductions.add(component);
					totalDeductions += finalValue;
				}
			}
		}
		double netSalary = totalEarnings - totalDeductions;
		List<Map<String, Object>> combinedList = new ArrayList<>();
		int maxSize = Math.max(earnings.size(), deductions.size());

		for (int i = 0; i < maxSize; i++) {
			Map<String, Object> row = new HashMap<>();
			if (i < earnings.size()) {
				row.put("eName", earnings.get(i).get("name"));
				row.put("eValue", earnings.get(i).get("value"));
			} else {
				row.put("eName", "");
				row.put("eValue", "");
			}
			if (i < deductions.size()) {
				row.put("dName", deductions.get(i).get("name"));
				row.put("dValue", deductions.get(i).get("value"));
			} else {
				row.put("dName", "");
				row.put("dValue", "");
			}
			combinedList.add(row);
		}
		Map<String, Object> data = new HashMap<>();
		data.put("date", startDate);
		data.put("employeeName", emp.getEmployeeName() != null ? emp.getEmployeeName() : "");
		data.put("employeeCode", emp.getEmployeeCode() != null ? emp.getEmployeeCode() : "");
		data.put("designation", emp.getDesignation() != null ? emp.getDesignation() : "");
		data.put("monthYear", inputDate.getMonth().name() + "," + inputDate.getYear());
//		data.put("department", emp.getDepartment().getDepartmentName());
		String deptName = (emp.getDepartment() != null && emp.getDepartment().getDepartmentName() != null)
				? emp.getDepartment().getDepartmentName()
				: "N/A";
		data.put("department", deptName);
		data.put("payDays", totalPayableDays);
		data.put("leaveDays", totalNonPayableDays);
		data.put("presentDays", totalPresent);
//		data.put("absentDays", totalAbsent);
//		data.put("halfDays", totalHalfDay);

//		data.put("totalEarnings", totalEarnings);
		data.put("totalDeductions", totalDeductions);
		data.put("netSalary", (totalEarnings - totalDeductions));
		data.put("earnings", earnings);
		data.put("deductions", deductions);
		data.put("totalEarnings", String.format("%.2f", totalEarnings));
		data.put("totalDeductions", String.format("%.2f", totalDeductions));
		data.put("netSalary", Math.round((totalEarnings - totalDeductions) * 100.0) / 100.0);
		data.put("rawNetSalary", (totalEarnings - totalDeductions));
		data.put("combinedList", combinedList);
		return data;

	}

	public ResponseEntity<byte[]> getPayslipPdf(Long employeeId, LocalDate date) throws Exception {

		Map<String, Object> data = calculateMonthlySalary(employeeId, date);

		Map<String, Object> parameters = new HashMap<>(data);
		parameters.put("employeeName", data.get("employeeName"));
		parameters.put("employeeCode", data.get("employeeCode"));
		parameters.put("designation", data.get("designation"));
		parameters.put("department", data.get("department"));
		parameters.put("paySlipMonth", data.get("monthYear"));
		parameters.put("payDays", String.valueOf(formatDays((double) data.get("payDays"))));
		parameters.put("leaves", String.valueOf(formatDays((double) data.get("leaveDays"))));
		parameters.put("daysWorked", String.valueOf(data.get("presentDays") + " days"));
		parameters.put("totalEarnings", data.get("totalEarnings"));
		parameters.put("totalDeductions", data.get("totalDeductions"));
		parameters.put("netSalary", String.valueOf(data.get("netSalary")));
//		parameters.put("monthYear", data.get("monthYear"));
		parameters.put("date", data.get("date"));
		double netSalaryVal = (double) data.get("netSalary");
		String totalInWords = numberToWords.convertAmount(netSalaryVal);
		parameters.put("netTotalInwords", totalInWords);
//		double netSalaryVal = (double) data.get("rawNetSalary");
//		long roundedSalary = Math.round(netSalaryVal);
//		String totalInWords = numberToWords.convertAmount((double) roundedSalary);
//		parameters.put("netTotalInwords", totalInWords);

//		InputStream logoStream = getClass().getResourceAsStream("/static/logo.png");
		InputStream logoStream = getClass().getResourceAsStream("/static/logo.png");
		if (logoStream != null) {
			byte[] logoBytes = org.springframework.util.StreamUtils.copyToByteArray(logoStream);
			parameters.put("logoImage", logoBytes);
//            logoStream.close();
		} else {
			parameters.put("logoImage", null);
			System.out.println("Warning: logo.png not found at resource path location /static/logo.png");
		}

//		JRBeanCollectionDataSource earningsDS = new JRBeanCollectionDataSource((List<?>) data.get("earnings"));
//		JRBeanCollectionDataSource deductionsDS = new JRBeanCollectionDataSource((List<?>) data.get("deductions"));
//		parameters.put("EarningsDataSource", earningsDS);
//		parameters.put("DeductionsDataSource", deductionsDS);
		JRBeanCollectionDataSource combinedDS = new JRBeanCollectionDataSource((List<?>) data.get("combinedList"));
		parameters.put("CombinedDataSource", combinedDS);

		InputStream reportTemplate = getClass().getResourceAsStream("/static/salarySlip.jrxml");
		JasperReport jasperReport = JasperCompileManager.compileReport(reportTemplate);
		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		JRPdfExporter exporter = new JRPdfExporter();
		exporter.setExporterInput(SimpleExporterInput.getInstance(Arrays.asList(jasperPrint)));
		exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));
		exporter.exportReport();

		byte[] pdfBytes = outputStream.toByteArray();
		File directory = new File(uploadPath);
		if (!directory.exists())
			directory.mkdirs();

		String fileName = "Payslip_" + data.get("employeeName") + "_" + date + ".pdf";
		File serverFile = new File(directory, fileName);
		try (FileOutputStream fos = new FileOutputStream(serverFile)) {
			fos.write(pdfBytes);
		}
		return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
				.contentType(MediaType.APPLICATION_PDF).body(pdfBytes);

	}

	public String formatDays(double days) {
		if (days == 0)
			return "0 days";
		if (days == 0.5)
			return "half day";

		long wholePart = (long) days;
		double decimalPart = days - wholePart;

		if (decimalPart == 0) {
			return wholePart + (wholePart == 1 ? " day" : " days");
		} else {
			return wholePart + " and half days";
		}

	}

}
