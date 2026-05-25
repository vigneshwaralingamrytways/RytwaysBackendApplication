package com.rytways.service;

import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.web.multipart.MultipartFile;

import com.opencsv.CSVReader;

import com.rytways.model.ChatBotEntity;
import com.rytways.repository.ChatBotRepo;

@Service
public class ChatBotService {

	@Autowired
	ChatBotRepo repo;

	public List<ChatBotEntity> getAll() {
		return repo.findAll();
	}

	public ChatBotEntity crete(ChatBotEntity chat) {

		return repo.save(chat);

	}

	public void delrte(Long commentId) {
		repo.deleteById(commentId);
	}

	public List<ChatBotEntity> uploadCsv(MultipartFile file, long userId) {
		List<ChatBotEntity> updatedList = new ArrayList<>();

		try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
			String[] row;
			boolean skipHeader = false;

			while ((row = reader.readNext()) != null) {
				if (!skipHeader) {
					skipHeader = true;
					continue;
				}

				long commentId = Long.parseLong(row[0].trim());
				String response = row[1].trim();

				ChatBotEntity existing = repo.findById(commentId).orElse(null);
				if (existing != null) {

					existing.setResponse(response);
					existing.setResponseDate(LocalDate.now());
					LocalTime now = LocalTime.now();
					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mma");
					String formattedTime = now.format(formatter).toLowerCase();

					existing.setResponseTime(formattedTime);
					existing.setResponseBy(userId);

					updatedList.add(existing);
				}
			}

		} catch (Exception e) {
			throw new RuntimeException("CSV upload failed: " + e.getMessage());
		}

		return repo.saveAll(updatedList);
	}

}
