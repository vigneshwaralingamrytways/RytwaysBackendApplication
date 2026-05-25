package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.StateMasterEntity;
import com.rytways.repository.StateMasterRepo;
import com.rytways.specifications.StateSpec;

@Service
public class StateMasterService {

	@Autowired
	StateMasterRepo repo;

	public StateMasterEntity cretaState(StateMasterEntity status) {
		return repo.save(status);
//		smr.sa
	}

	public void deleteAllState() {
		repo.deleteAll();
	}

	public void deleteoneStateName(long id) {
		repo.deleteById(id);

	}

	public List<StateMasterEntity> getallStatename() {
		return repo.findAll();
	}

	public StateMasterEntity getonesatename(long id) {

		return repo.findById(id).orElseThrow(() -> new RuntimeException("state name   Not Found with ID: " + id));

	}

	public StateMasterEntity upodatebyID(long id, StateMasterEntity newstate) {
		StateMasterEntity oldstate = repo.findById(id)
				.orElseThrow(() -> new RuntimeException("state name   Not Found with ID: " + id));

		oldstate.setStateName(newstate.getStateName());
		return repo.save(oldstate);

	}

	public List<StateMasterEntity> searchStates(StateMasterEntity state) {

		Specification spec1 = StateSpec.stateNameLike(state.getStateName());

		Specification<StateMasterEntity> spec = Specification.where(spec1);

		return repo.findAll(spec, Sort.by("stateId").ascending());
	}

}
