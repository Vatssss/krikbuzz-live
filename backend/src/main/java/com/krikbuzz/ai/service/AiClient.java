package com.krikbuzz.ai.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class AiClient {

	private final RestClient restClient;

	@Value("${app.ai.chat-completions-url:}")
	private String endpoint;

	@Value("${app.ai.api-key:}")
	private String apiKey;

	@Value("${app.ai.model:}")
	private String model;

	public AiClient() {
		this.restClient = RestClient.create();
	}

	public String ask(String systemPrompt, String userPrompt) {

		if (endpoint == null || endpoint.isBlank() || apiKey == null || apiKey.isBlank() || model == null
				|| model.isBlank()) {
			throw new IllegalStateException("AI is not configured");
		}

		Map<String, Object> request = Map.of("model", model, "temperature", 0.2, "messages", List
				.of(Map.of("role", "system", "content", systemPrompt), Map.of("role", "user", "content", userPrompt)));

		Map<?, ?> response = restClient.post().uri(endpoint).header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
				.contentType(MediaType.APPLICATION_JSON).body(request).retrieve().body(Map.class);

		if (response == null) {
			throw new IllegalStateException("Empty AI response");
		}

		List<?> choices = (List<?>) response.get("choices");

		if (choices == null || choices.isEmpty()) {
			throw new IllegalStateException("AI returned no answer");
		}

		Map<?, ?> choice = (Map<?, ?>) choices.get(0);
		Map<?, ?> message = (Map<?, ?>) choice.get("message");

		Object content = message.get("content");

		if (!(content instanceof String answer) || answer.isBlank()) {
			throw new IllegalStateException("AI returned an empty answer");
		}

		return answer.trim();
	}
}