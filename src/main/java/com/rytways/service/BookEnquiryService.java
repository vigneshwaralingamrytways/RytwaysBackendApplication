package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.BookEnquiryEntity;
import com.rytways.repository.BookEnquiryRepo;

@Service
public class BookEnquiryService {

	@Autowired
	BookEnquiryRepo repository;

	public BookEnquiryEntity save(BookEnquiryEntity enquiry) {
		return repository.save(enquiry);
	}

	public BookEnquiryEntity getById(Long enquiryId) {
		return repository.findById(enquiryId).orElseThrow(() -> new RuntimeException("Enquiry not found"));
	}

	public List<BookEnquiryEntity> getAllEnquiries() {
		return repository.findAll();
	}

	public BookEnquiryEntity createEnquiry(BookEnquiryEntity enquiry) {
//		9-opened
		enquiry.setStatusId(9l);
		return repository.save(enquiry);
	}

	public BookEnquiryEntity update(Long enquiryId, BookEnquiryEntity enquiry) {
		BookEnquiryEntity existing = getById(enquiryId);

		existing.setEnquiryDescription(enquiry.getEnquiryDescription());
		existing.setEnquiryDate(enquiry.getEnquiryDate());

		return repository.save(existing);
	}

	public void delete(Long enquiryId) {
		repository.deleteById(enquiryId);
	}

	public BookEnquiryEntity updateEnquiryById(BookEnquiryEntity enquiry, long id) {

		BookEnquiryEntity existing = getEnquiryById(id);
		existing.setStatus(enquiry.getStatus());
		existing.setStatusId(enquiry.getStatusId());

		existing.setCustomer(enquiry.getCustomer());
		existing.setCustomerName(enquiry.getCustomerName());
		existing.setCustomerId(enquiry.getCustomerId());
		existing.setEnquiryDescription(enquiry.getEnquiryDescription());
		existing.setEnquiryDate(enquiry.getEnquiryDate());

		return repository.save(existing);
	}

	public BookEnquiryEntity getEnquiryById(long id) {
		return repository.findById(id).orElseThrow(() -> new RuntimeException("Enquiry not found"));
	}

	public void deleteEnquiryById(long id) {
		repository.deleteById(id);
	}

	public void updateStatus(long enquiryId, Long statusId) {
		BookEnquiryEntity existing = getEnquiryById(enquiryId);
		existing.setStatusId(statusId);
	}
}
