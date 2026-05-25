package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.SacCodeEntity;
import com.rytways.repository.SacCodeRepo;

@Service
public class SacCodeService {

	@Autowired
	private SacCodeRepo repo;

	public List<SacCodeEntity> getAll() {
		return repo.findAll();
	}

	public SacCodeEntity create(SacCodeEntity sac) {
		return repo.save(sac);
	}

	public SacCodeEntity update(Long id, SacCodeEntity newData) {
		SacCodeEntity existing = repo.findById(id).orElseThrow(() -> new RuntimeException("SAC Code not found"));

		existing.setSacCode(newData.getSacCode());
		existing.setDescription(newData.getDescription());

		return repo.save(existing);
	}

	public void delete(Long id) {
		SacCodeEntity existing = repo.findById(id).orElseThrow(() -> new RuntimeException("SAC Code not found"));

		repo.delete(existing);
	}

}
