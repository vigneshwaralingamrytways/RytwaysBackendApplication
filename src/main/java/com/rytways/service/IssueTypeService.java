package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.IssueTypeEntity;
import com.rytways.repository.IssueTypeRepository;

@Service
public class IssueTypeService {

	@Autowired
	private IssueTypeRepository issueTypeRepository;

	public IssueTypeEntity saveIssueType(IssueTypeEntity issueType) {
		return issueTypeRepository.save(issueType);
	}

	public List<IssueTypeEntity> getAllIssueTypes() {
		return issueTypeRepository.findAll();
	}

	public IssueTypeEntity updateIssueType(Long id, IssueTypeEntity issueTypeDetails) {

		IssueTypeEntity existingIssueType = issueTypeRepository.findById(id).orElse(null);

		if (existingIssueType != null) {
			existingIssueType.setIssueTypeName(issueTypeDetails.getIssueTypeName());
			return issueTypeRepository.save(existingIssueType);
		}

		return null;
	}

	public void deleteIssueType(Long id) {
		issueTypeRepository.deleteById(id);
	}
}