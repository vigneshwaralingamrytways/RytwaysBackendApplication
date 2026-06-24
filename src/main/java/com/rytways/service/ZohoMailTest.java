package com.rytways.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

public class ZohoMailTest {
	@Value("${zoho.cliq.webhook.url}")
	private String webhookUrl;

	public void sendOrderNotification(String orderInfo) {
		RestTemplate restTemplate = new RestTemplate();
		String jsonPayload = String.format("{\"text\": \"New Order Received: %s\"}", orderInfo);

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		HttpEntity<String> entity = new HttpEntity<>(jsonPayload, headers);
		restTemplate.postForObject(webhookUrl, entity, String.class);
	}
}
