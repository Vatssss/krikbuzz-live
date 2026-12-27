package com.krikbuzz.common;

import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.krikbuzz.chat.service.ChatModerationException;
import com.krikbuzz.chat.service.ChatRateLimitException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(IllegalArgumentException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Map<String, String> handleBadRequest(IllegalArgumentException exception) {
		return Map.of("error", exception.getMessage());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public Map<String, String> handleConflict(DataIntegrityViolationException exception) {
		return Map.of("error", "A conflicting record already exists");
	}

	@ExceptionHandler(ChatModerationException.class)
	public ResponseEntity<Map<String, String>> handleModeration(ChatModerationException exception) {
		return ResponseEntity.status(422).body(Map.of("error", exception.getMessage()));
	}

	@ExceptionHandler(ChatRateLimitException.class)
	public ResponseEntity<Map<String, String>> handleRateLimit(ChatRateLimitException exception) {
		return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(Map.of("error", exception.getMessage()));
	}
}