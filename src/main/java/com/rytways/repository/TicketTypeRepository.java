package com.rytways.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.TicketTypeEntity;

@Repository
public interface TicketTypeRepository extends JpaRepository<TicketTypeEntity, Long> {

}