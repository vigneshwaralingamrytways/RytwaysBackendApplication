package com.rytways.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.rytways.model.CurrencyMasterEntity;
import com.rytways.repository.CurrencyMasterRepo;
import com.rytways.specifications.CurrencySpec;

@Service
public class CurrencyMasterService {

	
	
	@Autowired
	CurrencyMasterRepo cmr;
	//create
	public CurrencyMasterEntity createCurency(CurrencyMasterEntity cme) {
		
		 return cmr.save(cme);
	}
	
	
	
	//delete
	public void delete(long id) {
//		cmr.delete(null);
		 cmr.deleteById(id);
	}
	
//	update 
	public CurrencyMasterEntity  update(long id,CurrencyMasterEntity newcurency) {
	 Optional<CurrencyMasterEntity> oldcurency	=cmr.findById(id);
		
	 if(oldcurency.isPresent()) {
		 CurrencyMasterEntity old=  oldcurency.get();
		 
		 old.setCurrencyName(newcurency.getCurrencyName());
		 old.setCurrencyRate(newcurency.getCurrencyRate());
		 old.setCurrencySymbol(newcurency.getCurrencySymbol());
		 
		 return cmr.save(old);
		 
	 }
	 else {
		 throw new RuntimeException("currency not found with this id:"+id);
	 }
	 
	
	 
		
	}
	
	
	 //gettallcurency
	 public List<CurrencyMasterEntity> getallcurrency() {
		return  cmr.findAll();
	 }
	
	//getonecurency
	 
	 public CurrencyMasterEntity getonecurency(long id) {
		 
		 Optional<CurrencyMasterEntity>  curency=cmr.findById(id); 
		 if(curency.isPresent()) {
			return curency.get(); 
			 
			
		 }
		 
		 else {
			 throw new RuntimeException("curency not found with this id:"+id);
		 }
	 }
	 //delteeall
	 public void deleteall() {
		 cmr.deleteAll();
	 }
	 
	 public List<CurrencyMasterEntity> searchCurrency(CurrencyMasterEntity currency) {

		    Specification spec1 = CurrencySpec.currencyNameLike(currency.getCurrencyName());
		    Specification spec2 = CurrencySpec.currencySymbolLike(currency.getCurrencySymbol());

		    Specification<CurrencyMasterEntity> spec = Specification
		            .where(spec1)
		            .and(spec2);

		    return cmr.findAll(spec, Sort.by("id").ascending());
		}

	 
}
