package com.rytways.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.BookTicketsEntity;
import com.rytways.repository.BookTicketRepo;
import com.rytways.repository.BookTicketsActivityLogsRepo;

@Service
public class BookTicketsService {

	@Autowired
	private BookTicketRepo bookTicketRepo;

	@Autowired
	private BookTicketsActivityLogsService activityLogsService;
	@Autowired
	private BookTicketsActivityLogsRepo bookTicketsActivityLogsRepo;
	private long sequence = 1000;

	private void validateExpectedTime(LocalDateTime expectedTime) {
		LocalDateTime now = LocalDateTime.now( );

		System.out.println("Expected Time : " + expectedTime);
		System.out.println("Current IST   : " + now);
		if (expectedTime != null && !expectedTime.isBefore(now)) {
			throw new RuntimeException("Expected time cannot be in the past. Current time: " + now);
		}
	}

	public BookTicketsEntity createTicket(BookTicketsEntity ticket) {
		LocalDateTime today = LocalDateTime.now();
//		ticket.setTicketDate(today);

//		validateExpectedTime(ticket.getExpectedTime());
		sequence++;

		String datePart = today.getYear() + String.format("%02d", today.getMonthValue())
				+ String.format("%02d", today.getDayOfMonth());

		String sequencePart = String.format("%04d", sequence);

		String ticketNumber = datePart + sequencePart;

		ticket.setTicketNo(ticketNumber);

		return bookTicketRepo.save(ticket);
	}

	public List<BookTicketsEntity> getAllTickets() {
		return bookTicketRepo.findAll();
	}

	public BookTicketsEntity updateTicket(Long id, BookTicketsEntity updatedTicket) {
		Optional<BookTicketsEntity> optionalTicket = bookTicketRepo.findById(id);

		if (optionalTicket.isPresent()) {
//			validateExpectedTime(updatedTicket.getExpectedTime());

			BookTicketsEntity existingTicket = optionalTicket.get();

//			existingTicket.setTicketDate(updatedTicket.getTicketDate());
			existingTicket.setTicketDescription(updatedTicket.getTicketDescription());
//			existingTicket.setProblemType(updatedTicket.getProblemType());
			existingTicket.setTicketTypeId(updatedTicket.getTicketTypeId());
			existingTicket.setIssueType(updatedTicket.getIssueType());
			existingTicket.setPriorityType(updatedTicket.getPriorityType());
			existingTicket.setExpectedTime(updatedTicket.getExpectedTime());
			existingTicket.setTicketRaisedBy(updatedTicket.getTicketRaisedBy());

//			existingTicket.setAssignedBy(updatedTicket.getAssignedBy());
//			existingTicket.setAssignedOnDate(updatedTicket.getAssignedOnDate());
			existingTicket.setCustomerId(updatedTicket.getCustomerId());
			existingTicket.setStatusId(updatedTicket.getStatusId());

			return bookTicketRepo.save(existingTicket);
		}

		return null;
	}

	@Transactional
	public String deleteTicket(Long id) {

		if (bookTicketRepo.existsById(id)) {
			bookTicketsActivityLogsRepo.deleteByTicketId(id);
			bookTicketRepo.deleteById(id);

			return "Ticket deleted successfully";
		}
		return "Ticket not found";
	}

	public BookTicketsEntity assignTickets(Long ticktetId, Long assignedTo, LocalDateTime assignedOnTime) {
		BookTicketsEntity entity = bookTicketRepo.findById(ticktetId)
				.orElseThrow(() -> new RuntimeException("Entity not found with id: " + ticktetId));

		entity.setStatusId(14L);
		entity.setAssignedOnTime(assignedOnTime);
		entity.setAssignedTo(assignedTo);
		entity.setIsAssigned(true);
		return bookTicketRepo.save(entity);
	}

	public List<BookTicketsEntity> getAssignedTicktes() {
		return bookTicketRepo.findByIsAssignedTrue();

	}

	public BookTicketsEntity updateAssignment(Long ticketId, Long assignedTo, LocalDateTime assignedOnTime) {

		BookTicketsEntity entity = bookTicketRepo.findById(ticketId)
				.orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));
		entity.setStatusId(14L);
		entity.setAssignedTo(assignedTo);
		entity.setAssignedOnTime(assignedOnTime);

		return bookTicketRepo.save(entity);
	}

	public BookTicketsEntity removeAssignment(Long ticketId) {

		BookTicketsEntity entity = bookTicketRepo.findById(ticketId)
				.orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));
		entity.setStatusId(13L);
		entity.setAssignedTo(null);
		entity.setAssignedOnTime(null);
		entity.setIsAssigned(false);

		return bookTicketRepo.save(entity);
	}

	public BookTicketsEntity startedTimeSet(Long ticketId, LocalDate startedOn) {

		BookTicketsEntity entity = bookTicketRepo.findById(ticketId)
				.orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));
		entity.setStartedOn(startedOn);
		// opn -19,in prg 20 closed -21
		entity.setStatusId(14L);
		return bookTicketRepo.save(entity);

	}

	public BookTicketsEntity closedNotes(Long ticketId, String closedNotes) {

		BookTicketsEntity entity = bookTicketRepo.findById(ticketId)
				.orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));

		entity.setClosedNotes(closedNotes);
		long totaltimeSpend = activityLogsService.CalculateSpenTime(ticketId);
		entity.setTotalTimeSpend(totaltimeSpend);
		return bookTicketRepo.save(entity);
	}

	public String getSpendTime(long ticketId) {
		BookTicketsEntity entity = bookTicketRepo.findById(ticketId)
				.orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));
		long totalMinutes = activityLogsService.CalculateSpenTime(ticketId);

		long hours = totalMinutes / 60;
		long minutes = totalMinutes % 60;

		String hourText = hours == 1 ? "hour" : "hours";
		String minuteText = minutes == 1 ? "minute" : "minutes";

		if (hours == 0) {
			return minutes + " " + minuteText + " only";
		} else if (minutes == 0) {
			return hours + " " + hourText + " only";
		} else {
			return hours + " " + hourText + " and " + minutes + " " + minuteText + " only";
		}

	}

	public BookTicketsEntity updateStatus(long ticketId, Long statusId) {
		BookTicketsEntity entity = bookTicketRepo.findById(ticketId)
				.orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));
		entity.setStatusId(statusId);
		long totalMinutes = activityLogsService.CalculateSpenTime(ticketId);
		entity.setTotalTimeSpend(totalMinutes);
		long hours = totalMinutes / 60;
		long minutes = totalMinutes % 60;

		return bookTicketRepo.save(entity);
//		String hourText = hours == 1 ? "hour" : "hours";
//		String minuteText = minutes == 1 ? "minute" : "minutes";
//
//		if (hours == 0) {
//			return minutes + " " + minuteText + " only";
//		} else if (minutes == 0) {
//			return hours + " " + hourText + " only";
//		} else {
//			return hours + " " + hourText + " and " + minutes + " " + minuteText + " only";
//		}
	}

}
