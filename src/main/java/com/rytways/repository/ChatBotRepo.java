package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ChatBotEntity;

@Repository
public interface ChatBotRepo extends JpaRepository<ChatBotEntity, Long> {

	

    List<ChatBotEntity> findByEnquiryId(Long enquiryId);
}
