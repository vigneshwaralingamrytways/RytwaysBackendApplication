package com.rytways.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.rytways.model.MakeRequestEntity;
import com.rytways.model.ManageEmployeeEntity;
import com.rytways.model.StatusMaster;
import com.rytways.model.Users;
import com.rytways.repository.MakeRequestRepo;
import com.rytways.repository.ManageEmployeeRepo;
import com.rytways.repository.StatusMasterRepo;
import com.rytways.repository.UserRepository;

@Service
public class MakeRequetService {

	@Autowired
	MakeRequestRepo repo;
	@Autowired
	ManageEmployeeRepo manageEmployeeRepo;
	@Autowired
	StatusMasterRepo statusRepo;
	@Autowired
	private JavaMailSender mailSender;

	@Value("${spring.mail.username}")
	private String sender;
	@Autowired
	private UserRepository userRepo;

	public List<MakeRequestEntity> getall() {
		return repo.findAll();
	}

	public List<MakeRequestEntity> ReqForEmp(int  userId) {
//		ManageEmployeeEntity emp = manageEmployeeRepo.findByOfficialEmailId(userName);
//		Optional<Users> emp = userRepo.findByUserName(userName);
//		emp.
		 
		return repo.findByUserId(userId);
	}

	public MakeRequestEntity create(MakeRequestEntity request) {
		if ("leave".equalsIgnoreCase(request.getRequestType())) {
			if (request.getFromDate() == null || request.getToDate() == null) {
				throw new RuntimeException("FromDate and ToDate required for leave");
			}
			if (request.getFromDate().isBefore(request.getRequestDate())) {
				throw new RuntimeException("FromDate Could Not Less Than RequestDate");

			}
			if (request.getFromDate().isAfter(request.getToDate())) {
				throw new RuntimeException("FromDate Could Not Be Greater Than To Date");
			}

		}
		if (request.getRequestDate().isBefore(LocalDate.now())) {
			throw new RuntimeException("The Request Date Could Not Less Than Today");

		}

		StatusMaster requestedStatus = statusRepo.findByStatusName("Requested");
		request.setStatus(requestedStatus);
		sentMailForRequest(request);
		return repo.save(request);
	}

	public MakeRequestEntity update(long id, MakeRequestEntity req) {
		MakeRequestEntity existing = repo.findById(id).orElseThrow(() -> new RuntimeException("Request not found"));

		existing.setRequestDate(req.getRequestDate());
		existing.setRequestType(req.getRequestType());
		existing.setFromDate(req.getFromDate());
		existing.setToDate(req.getToDate());
		existing.setPurpuse(req.getPurpuse());
		existing.setRequestDesc(req.getRequestDesc());
		existing.setToPerson(req.getToPerson());

		return repo.save(existing);
	}

	public void delete(long id) {
		repo.deleteById(id);
	}

	public List<MakeRequestEntity> getPendingRequests() {
		return repo.findByStatus_StatusName("Requested");
	}

	public MakeRequestEntity updateStatus(long id, String statusName, String approveRemarks) {

		MakeRequestEntity request = repo.findById(id).orElseThrow(() -> new RuntimeException("Request not found"));

		StatusMaster status = statusRepo.findByStatusName(statusName);

		request.setStatus(status);
		request.setApproveRemarks(approveRemarks);

		return repo.save(request);
	}

	public List<StatusMaster> loadStatus() {

		return statusRepo.findRequestedStatuses();
	}

	public void sentMailForRequest(MakeRequestEntity req) {
		if (req == null) {
			System.err.println("Cannot send email: Request entity is null");
			return;
		}
//		String mail = "lakshmie@rytways.com";
		String mail = "m.vigneshwaralingam@gmail.com";
		String Subject = "New Request Raised - " + req.getRequestType().toUpperCase();
		String Body = buildEmailBody(req);
		try {
			sendEmail(mail, Subject, Body);
			System.out.println("Successfully Mail Sended");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void sendEmail(String mail, String subject, String body) throws Exception {
		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
		helper.setFrom(sender, "Rytways");
		helper.setTo(mail);
		helper.setSubject(subject);
		helper.setText(body);
		mailSender.send(message);
	}

	private String buildEmailBody(MakeRequestEntity req) {
		StringBuilder body = new StringBuilder("Dear Sir,\n\nHere are the Request Details:\n\n");
 
		body.append("Request Date: ").append(req.getRequestDate()).append("\n").append("Type of Request: ")
				.append(req.getRequestType()).append("\n");

		if ("leave".equalsIgnoreCase(req.getRequestType())) {
			body.append("From Date: ").append(req.getFromDate()).append("\n").append("To Date: ")
					.append(req.getToDate()).append("\n");
		}

		body.append("Purpose: ").append(req.getPurpuse()).append("\n").append("Request Desc: ")
				.append(req.getRequestDesc()).append("\n").append("Request To: ").append(req.getToPerson())
				.append("\n\n").append("Best Regards,\n").
				append(req.getUsers().getPersonName()+", \n").
				append(req.getUsers().getUserName()+", \n")
				.append(req.getUsers().getPhoneNo());

		return body.toString();
	}

}
