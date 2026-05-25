package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rytways.model.ChatBotEntity;
import com.rytways.repository.ChatBotRepo;
import com.rytways.service.ChatBotService;

@RestController
@RequestMapping("/chatBot")
public class ChatBotController {

	@Autowired
	ChatBotService service;
	@Autowired
	ChatBotRepo repo;

	@GetMapping("/getAll")
	public List<ChatBotEntity> getAll() {
		return service.getAll();
	}

	@PostMapping("/create")
	public ChatBotEntity createChat(@RequestBody ChatBotEntity chat) {
		return service.crete(chat);
	}

	@DeleteMapping("/delete/{commentId}")
	public void delete(@PathVariable Long commentId) {
		service.delrte(commentId);
	}

	@PostMapping("/upload")
	public ResponseEntity<?> uploadCommentsCsv(@RequestParam("file") MultipartFile file,
			@RequestParam("userId") long userId) {

		return ResponseEntity.ok(service.uploadCsv(file, userId));
	}

	@GetMapping("/chatBot/byEnquiry/{enquiryId}")
	public List<ChatBotEntity> getByEnquiry(@PathVariable Long enquiryId) {
		return repo.findByEnquiryId(enquiryId);
	}

}
