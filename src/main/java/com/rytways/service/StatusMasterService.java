package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.StateMasterEntity;
import com.rytways.model.StatusMaster;
import com.rytways.repository.StatusMasterRepo;
import com.rytways.specifications.StateSpec;
import com.rytways.specifications.StatusSpec;

@Service
public class StatusMasterService {

	
	@Autowired
	StatusMasterRepo statusmasterrepo;
	
	public StatusMaster create (StatusMaster status) {
		return statusmasterrepo.save(status);
	}

	public List<StatusMaster> getByStatusType(String statusType) {
		 return statusmasterrepo.findAllByStatusType(statusType);
	 }  
	
	public List<StatusMaster> getall() {
		return statusmasterrepo.findAll();
	}
	public void delete(long id) {
		statusmasterrepo.deleteById(id);
	}
	
	public List<StatusMaster> searchStatus(StatusMaster status) {

	    Specification spec1 = StatusSpec.statusNameLike(status.getStatusName());

	    Specification<StatusMaster> spec = Specification.where(spec1);

	    return statusmasterrepo.findAll(spec, Sort.by("statusId").ascending());
	}
	public StatusMaster upodatebyID(long id, StatusMaster newstatus) {
		StatusMaster oldstatus = statusmasterrepo.findById(id)
				.orElseThrow(() -> new RuntimeException("status name   Not Found with ID: " + id));

		oldstatus.setStatusName(newstatus.getStatusName());
		return statusmasterrepo.save(oldstatus);

	}
}
