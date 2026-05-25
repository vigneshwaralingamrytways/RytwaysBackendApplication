package com.rytways.service;

import java.util.List;
import org.springframework.data.jpa.domain.Specification;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.rytways.model.CountryNameMasterEntity;
import com.rytways.repository.CountryNameMasterRepo;
import com.rytways.specifications.CountrySpec;

@Service
public class CountryNameMasterService {

	@Autowired
	CountryNameMasterRepo cnmr;

	
	
	public CountryNameMasterEntity createCountry(CountryNameMasterEntity country) {
		 return cnmr.save(country);
	}
	public void deleteallCountryName() {

		cnmr.deleteAll();
	}

	public void deletecountryById(long id) {
		cnmr.deleteById(id);
	}

	public List<CountryNameMasterEntity> getallCountryName() {
		return cnmr.findAll();
	}

	public CountryNameMasterEntity getOneCountryName(long id) {

		return cnmr.findById(id)
				.orElseThrow(() -> new RuntimeException("countryname Not Found with ID: " + id));
	}

	public CountryNameMasterEntity updatCountryNameById( CountryNameMasterEntity newcountry,long id) {

		CountryNameMasterEntity oldcountry = cnmr.findById(id)
				.orElseThrow(() -> new RuntimeException("country name   Not Found with ID: " + id));

		oldcountry.setCountryName(newcountry.getCountryName());
		return cnmr.save(oldcountry);
	}

	
    public List<CountryNameMasterEntity> searchCountry(CountryNameMasterEntity country) {

        Specification<CountryNameMasterEntity> spec =
                Specification.where(CountrySpec.countryNameLike(country.getCountryName()));

        return cnmr.findAll(spec, Sort.by("countryId").ascending());
    }

}
