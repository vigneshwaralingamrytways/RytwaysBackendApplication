package com.rytways.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.TicketTypeEntity;
import com.rytways.repository.TicketTypeRepository;

@Service
public class TicketTypeService {

	@Autowired
	private TicketTypeRepository ticketTypeRepository;

	public TicketTypeEntity saveTicketType(TicketTypeEntity ticketType) {
		return ticketTypeRepository.save(ticketType);
	}
	public TicketTypeEntity updateTicketType(Long id, TicketTypeEntity ticketTypeDetails) {

	    TicketTypeEntity existingTicketType = ticketTypeRepository.findById(id).orElse(null);

	    if (existingTicketType != null) {
	        existingTicketType.setTicketTypeName(ticketTypeDetails.getTicketTypeName());
	        return ticketTypeRepository.save(existingTicketType);
	    }

	    return null;
	}

	public List<TicketTypeEntity> getAllTicketTypes() {
		return ticketTypeRepository.findAll();
	}

	public void deleteTicketType(Long id) {
		ticketTypeRepository.deleteById(id);
	}
}