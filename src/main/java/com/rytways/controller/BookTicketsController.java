package com.rytways.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.BookTicketsEntity;
import com.rytways.service.BookTicketsService;

@RestController
@RequestMapping("/bookTickets")
public class BookTicketsController {

	@Autowired
	private BookTicketsService bookTicketService;

	@PostMapping("/createTicket")
	public ResponseEntity<BookTicketsEntity> createTicket(@RequestBody BookTicketsEntity ticket) {
		BookTicketsEntity savedTicket = bookTicketService.createTicket(ticket);
		return new ResponseEntity<>(savedTicket, HttpStatus.OK);
	}

	@GetMapping("/getAllTickets")
	public ResponseEntity<List<BookTicketsEntity>> getAllTickets() {
		List<BookTicketsEntity> tickets = bookTicketService.getAllTickets();
		return new ResponseEntity<>(tickets, HttpStatus.OK);
	}

	@GetMapping("/getAllAssignedTickets")
	public ResponseEntity<List<BookTicketsEntity>> getAllAssignedTickets() {
		List<BookTicketsEntity> tickets = bookTicketService.getAssignedTicktes();
		return new ResponseEntity<>(tickets, HttpStatus.OK);
	}

	@PutMapping("/update/{ticketId}")
	public ResponseEntity<?> updateTicket(@PathVariable Long ticketId, @RequestBody BookTicketsEntity ticket) {

		BookTicketsEntity updatedTicket = bookTicketService.updateTicket(ticketId, ticket);

		if (updatedTicket != null) {
			return new ResponseEntity<>(updatedTicket, HttpStatus.OK);
		} else {
			return new ResponseEntity<>("Ticket not found with ticketId: " + ticketId, HttpStatus.NOT_FOUND);
		}
	}

	@PutMapping("/assignTicket/{ticketId}")
	public ResponseEntity<?> AssignTickets(@PathVariable Long ticketId, @RequestBody BookTicketsEntity ticket) {

		BookTicketsEntity assignedTicket = bookTicketService.assignTickets(ticketId, ticket.getAssignedTo(),
				ticket.getAssignedOnTime());

		if (assignedTicket != null) {
			return new ResponseEntity<>(assignedTicket, HttpStatus.OK);
		} else {
			return new ResponseEntity<>("Ticket not found with ticketId: " + ticketId, HttpStatus.NOT_FOUND);
		}
	}

	@PutMapping("/update/assignTicket/{ticketId}")
	public ResponseEntity<?> EditAssignTickets(@PathVariable Long ticketId, @RequestBody BookTicketsEntity ticket) {

		BookTicketsEntity assignedTicket = bookTicketService.updateAssignment(ticketId, ticket.getAssignedTo(),
				ticket.getAssignedOnTime());
		if (assignedTicket != null) {
			return new ResponseEntity<>(assignedTicket, HttpStatus.OK);
		} else {
			return new ResponseEntity<>("Ticket not found with ticketId: " + ticketId, HttpStatus.NOT_FOUND);
		}
	}

	@DeleteMapping("/delete/{ticketId}")
	public ResponseEntity<String> deleteTicket(@PathVariable Long ticketId) {

		String response = bookTicketService.deleteTicket(ticketId);

		if (response.equals("Ticket deleted successfully")) {
			return new ResponseEntity<>(response, HttpStatus.OK);
		} else {
			return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
		}
	}

	@DeleteMapping("/removeAssignment/{ticketId}")
	public ResponseEntity<BookTicketsEntity> removeAssignment(@PathVariable Long ticketId) {

		BookTicketsEntity updated = bookTicketService.removeAssignment(ticketId);
		return ResponseEntity.ok(updated);

	}

	@PutMapping("/update/{startedOn}/{ticketId}")
	public ResponseEntity<BookTicketsEntity> setStartOn(
			@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startedOn,
			@PathVariable Long ticketId) {
		BookTicketsEntity updated = bookTicketService.startedTimeSet(ticketId, startedOn);
		return ResponseEntity.ok(updated);
	}

	@PutMapping("/closeNotes/{ticketId}/{closeNotes}")
	public ResponseEntity<BookTicketsEntity> setCloeNotes(@PathVariable Long ticketId,
			@PathVariable String closeNotes) {
		BookTicketsEntity updated = bookTicketService.closedNotes(ticketId, closeNotes);
		return ResponseEntity.ok(updated);
	}

	@GetMapping("/getSpendTime/{ticketId}")
	public ResponseEntity<String> updateStatus(@PathVariable Long ticketId) {
		String spendTime = bookTicketService.getSpendTime(ticketId);
		return ResponseEntity.ok(spendTime);
	}

}
