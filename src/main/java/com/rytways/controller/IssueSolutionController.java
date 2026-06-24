package com.rytways.controller;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.CommentSearchDTO;
import com.rytways.model.IssueSolution;
import com.rytways.model.IssueSolutionComments;
import com.rytways.repository.IssueSolutionRepo;
import com.rytways.service.IssueSolutionService;

@RestController
@RequestMapping("/issueSolution")
public class IssueSolutionController {

	@Autowired
	private IssueSolutionRepo issueSolutionRepo;

	@Autowired
	private IssueSolutionService issueSolutionService;

	@PostMapping("/create")
	public ResponseEntity<IssueSolution> createFunction(@RequestBody IssueSolution doc) {

		doc = issueSolutionService.createIssueSolution(doc);

		return new ResponseEntity<>(doc, HttpStatus.OK);
	}

	@PostMapping("/createComments")
	public ResponseEntity<IssueSolutionComments> createComments(@RequestBody IssueSolutionComments doc) {

		doc = issueSolutionService.createIssueSolutionComments(doc);

		return new ResponseEntity<>(doc, HttpStatus.OK);
	}

//	@Value("${zoho.cliq.webhook.url}")
//	private String webhookUrl;

	public void sendOrderNotification(String orderInfo) {
//		RestTemplate restTemplate = new RestTemplate();
//		String jsonPayload = String.format("{\"text\": \"New Order Received: %s\"}", orderInfo);
//
//		HttpHeaders headers = new HttpHeaders();
//		headers.setContentType(MediaType.APPLICATION_JSON);
//
//		HttpEntity<String> entity = new HttpEntity<>(jsonPayload, headers);
//		restTemplate.postForObject(webhookUrl, entity, String.class);

//		String webhookUrl = "https://flow.zoho.in/60074821684/flow/webhook/incoming?zapikey=1001.8747b19404bb9c9d82779e4b41dc6b24.06b01fd7b72d2552d1942040d6f74893&isdebug=true";
//        String jsonPayload = "{\"message\": \"Hi!\", \"username\": \"TargetUser\"}";
//
//        HttpClient client = HttpClient.newHttpClient();
//        HttpRequest request = HttpRequest.newBuilder()
//            .uri(URI.create(webhookUrl))
//            .header("Content-Type", "application/json")
//            .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
//            .build();
//
//        try {
//            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
//            System.out.println("Response Status Code: " + response.statusCode());
//            System.out.println("Response Body: " + response.body());
//        } catch (Exception e) {
//            e.printStackTrace();
//        }

//		String webhookUrl = "https://flow.zoho.in/60074821684/flow/webhook/incoming?zapikey=1001.8747b19404bb9c9d82779e4b41dc6b24.06b01fd7b72d2552d1942040d6f74893&isdebug=true";
//		String jsonPayload = "{\"message\": \"Hi!\", \"username\": \"Tmlakshmie\"}";
//		String webhookUrl = "https://flow.zoho.in/60074821684/flow/webhook/incoming?zapikey=1001.c758e58cff878f64ccf0d1d5d3c25263.e11ea049d8cea4a3dcabe88540464d9a&isdebug=false";
//		try {
//			URL url = new URL(webhookUrl);
//			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//			conn.setRequestMethod("POST");
//			conn.setRequestProperty("Content-Type", "application/json");
//			conn.setDoOutput(true);
//
//			try (OutputStream os = conn.getOutputStream()) {
//				byte[] input = jsonPayload.getBytes("utf-8");
//				os.write(input, 0, input.length);
//			}
//			if (conn.getResponseCode() >= 400) {
//				System.out.println("ERROR: " + conn.getResponseMessage());
//			}
//
//			int code = conn.getResponseCode();
//			System.out.println("Response Code: " + code);
//			conn.disconnect();
//		} catch (Exception e) {
//			e.printStackTrace();
//		}

//		String username = "Vignesh";
//		String message = "Hi from Java";
//
//		String jsonPayload = "{\"message\":\"" + message + "\",\"username\":\"" + username + "\"}";
//
//		String webhookUrl = "https://flow.zoho.in/60074821684/flow/webhook/incoming?zapikey=1001.c758e58cff878f64ccf0d1d5d3c25263.e11ea049d8cea4a3dcabe88540464d9a&isdebug=false";
//	//	
//		try {
//			URL url = new URL(webhookUrl);
//			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//
//			conn.setRequestMethod("POST");
//			conn.setRequestProperty("Content-Type", "application/json");
//			conn.setDoOutput(true);
//			int responseCode = conn.getResponseCode();
//
//			System.out.println("ReponseCode:" + responseCode);
//			try (OutputStream os = conn.getOutputStream()) {
//				os.write(jsonPayload.getBytes());
//			}
//
//		} catch (Exception e) {
//			e.printStackTrace();
//		}

	}

	@PostMapping("/loadIssueSolutionWithComments")
	public ResponseEntity<IssueSolution> loadIssueSolutionWithComments(@RequestBody IssueSolution doc) {
//		sendOrderNotification(" test by vignesh");
		IssueSolution issue = issueSolutionService.loadDetailsWithComments(doc);
		return new ResponseEntity<>(issue, HttpStatus.OK);
	}

	@PostMapping("/loadIssueSolutionActComments")
	public ResponseEntity<IssueSolution> loadIssueSolutionActComments(@RequestBody IssueSolution doc) {
		IssueSolution issue = issueSolutionService.loadDetailsWithActComments(doc);
		return new ResponseEntity<>(issue, HttpStatus.OK);
	}

	@PostMapping("/searchAllComments")
	public ResponseEntity<List<IssueSolutionComments>> searchCommentsDashboard(@RequestBody CommentSearchDTO criteria) {
		List<IssueSolutionComments> list = issueSolutionService.searchComments(criteria);
		return new ResponseEntity<>(list, HttpStatus.OK);
	}

	@PostMapping("/findIssueSolution")
	public ResponseEntity<IssueSolution> loadIssueSolution(@RequestBody IssueSolution doc) {

		doc = issueSolutionService.loadDetails(doc);

		return new ResponseEntity<>(doc, HttpStatus.OK);
	}

	// Comments

	@PostMapping("/getAllComments")
	public ResponseEntity<List<IssueSolutionComments>> getAllIssueSolutionComments(
			@RequestBody IssueSolutionComments com) {
		return new ResponseEntity<List<IssueSolutionComments>>(issueSolutionService.getAllIssueSolutionComments(com),
				HttpStatus.OK);
	}

	@PostMapping("/loadIssueAllComments")
	public ResponseEntity<List<Map<String, Object>>> loadIssueSolutionWithCommentsAll() {
		List<Map<String, Object>> issue = issueSolutionService.getCommentsDashboardData();
		return new ResponseEntity<>(issue, HttpStatus.OK);
	}
}
