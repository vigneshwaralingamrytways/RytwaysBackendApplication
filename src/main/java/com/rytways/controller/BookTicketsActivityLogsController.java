package com.rytways.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.BookTicketsActivityLogsEntity;
import com.rytways.service.BookTicketsActivityLogsService;

@RestController
@RequestMapping("/activityLogs")
public class BookTicketsActivityLogsController {

	@Autowired
	private BookTicketsActivityLogsService activityLogsService;

	@GetMapping("/getAllLogs")
	public ResponseEntity<List<BookTicketsActivityLogsEntity>> getAllLogs() {
		return ResponseEntity.ok(activityLogsService.getAll());
	}

	@PostMapping("/saveLogs")
	public ResponseEntity<BookTicketsActivityLogsEntity> saveActivityLog(
			@RequestBody BookTicketsActivityLogsEntity activityLog) {

		BookTicketsActivityLogsEntity saved = activityLogsService.saveActivityLog(activityLog);

		return ResponseEntity.ok(saved);
	}

	@PostMapping("/startTime/{ticketId}")
	public ResponseEntity<BookTicketsActivityLogsEntity> updateStartTime(@PathVariable Long ticketId) {
		BookTicketsActivityLogsEntity updated = activityLogsService.saveStartTime(ticketId);
//		activityLogsService.CalculateSpenTime(ticketId);
		return ResponseEntity.ok(updated);
	}

	@PutMapping("/endTime/{ticketId}")
	public ResponseEntity<BookTicketsActivityLogsEntity> updateEndTime(@PathVariable Long ticketId) {

		BookTicketsActivityLogsEntity updated = activityLogsService.saveEndTime(ticketId);
//		activityLogsService.CalculateSpenTime(ticketId);

		return ResponseEntity.ok(updated);
	}

	@GetMapping("/totalSpendTime/{ticketId}")
	public ResponseEntity<Long> calculateSpentTime(@PathVariable Long ticketId) {

		long totalMinutes = activityLogsService.CalculateSpenTime(ticketId);

		return ResponseEntity.ok(totalMinutes);
	}

	@GetMapping("/ticket/{ticketId}")
	public ResponseEntity<List<BookTicketsActivityLogsEntity>> getLogsByTicket(@PathVariable Long ticketId) {

		return ResponseEntity.ok(activityLogsService.getLogsByTicketId(ticketId));
	}

}
