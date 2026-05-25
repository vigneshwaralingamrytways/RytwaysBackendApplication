package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.ComponentTypeMaster;
import com.rytways.repository.ComponentTypeRepo;

@Service
public class ComponentypeService {

	@Autowired
	ComponentTypeRepo repo;

	public List<ComponentTypeMaster> getall() {
		return repo.findAll();
	}

	public ComponentTypeMaster create(ComponentTypeMaster compType) {
		return repo.save(compType);
	}

	public void delete(long id) {
		repo.deleteById(id);
	}

}
