package com.rytways.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.dto.LoadOptionsStringDto;
import com.rytways.model.Region;
import com.rytways.repository.RegionRepository;


@Service
@Transactional
public class RegionMasterService {

	
	@Autowired
	private RegionRepository regtMasterRepo;
	
	public Region saveRegDetails(Region region) {
		
		region=regtMasterRepo.save(region);
        return region;
	}
	
	/*   
    
    

    if (!rolesList.isEmpty()) {
     
    }

    return dtoList; // Return the list after the loop */

	public List<LoadOptionsStringDto> loadRegionptions() {
		
		List<Region> regionsList = regtMasterRepo.findAll();
		List<LoadOptionsStringDto> dtoList = new ArrayList<>();
		 if (!regionsList.isEmpty()) {
			   for (Region region : regionsList) {
				   LoadOptionsStringDto loadDto = new LoadOptionsStringDto(); // Move inside the loop

		            loadDto.setLabel(region.getRegionName());
		            loadDto.setValue(region.getRegionName());

		            dtoList.add(loadDto); // Add each instance to the list
		        }
		 }
		return dtoList;
	}

}