package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.BookTicketsActivityLogsEntity;
import com.rytways.model.BookTicketsEntity;

@Repository
public interface BookTicketsActivityLogsRepo extends JpaRepository<BookTicketsActivityLogsEntity, Long> {

	List<BookTicketsActivityLogsEntity> findByTicketId(Long ticketId);

	BookTicketsActivityLogsEntity findTopByTicketIdAndEndTimeIsNullOrderByStartTimeDesc(Long ticketId);
	void deleteByTicketId(Long ticketId);

}
