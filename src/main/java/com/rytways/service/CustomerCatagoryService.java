package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.CustomerCatagoryEntity;
import com.rytways.repository.CustomerCategoryRepository;

@Service
public class CustomerCatagoryService {

	@Autowired
	CustomerCategoryRepository repository;

	public CustomerCatagoryEntity save(CustomerCatagoryEntity entity) {
		return repository.save(entity);
	}

	public List<CustomerCatagoryEntity> getAll() {
		return repository.findAll();
	}

	public CustomerCatagoryEntity getById(Long id) {
		return repository.findById(id)
				.orElseThrow(() -> new RuntimeException("Customer Category not found with id: " + id));
	}

	public CustomerCatagoryEntity update(Long id, CustomerCatagoryEntity entity) {
		CustomerCatagoryEntity existing = getById(id);

		existing.setCustomerCatagory(entity.getCustomerCatagory());
		existing.setDescription(entity.getDescription());

		return repository.save(existing);
	}

	public void delete(Long id) {
		repository.deleteById(id);
	}
}
