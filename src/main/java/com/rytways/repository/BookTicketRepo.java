package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.BookTicketsEntity;

@Repository
public interface BookTicketRepo extends JpaRepository<BookTicketsEntity, Long> {

	List<BookTicketsEntity> findByIsAssignedTrue();

}
