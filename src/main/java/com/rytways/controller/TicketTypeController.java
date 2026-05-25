package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.rytways.model.TicketTypeEntity;
import com.rytways.service.TicketTypeService;

@RestController
@RequestMapping("/ticketType")
public class TicketTypeController {

	@Autowired
	private TicketTypeService ticketTypeService;

	@PostMapping("/create")
	public TicketTypeEntity createTicketType(@RequestBody TicketTypeEntity ticketType) {
		return ticketTypeService.saveTicketType(ticketType);
	}

	@GetMapping("/getAll")
	public List<TicketTypeEntity> getAllTicketTypes() {
		return ticketTypeService.getAllTicketTypes();
	}

	@DeleteMapping("/delete/{id}")
	public String deleteTicketType(@PathVariable Long id) {
		ticketTypeService.deleteTicketType(id);
		return "Ticket Type Deleted Successfully";
	}

	@PutMapping("/update/{id}")
	public TicketTypeEntity updateTicketType(@PathVariable Long id, @RequestBody TicketTypeEntity ticketType) {
		return ticketTypeService.updateTicketType(id, ticketType);
	}
}