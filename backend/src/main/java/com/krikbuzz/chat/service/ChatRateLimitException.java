package com.krikbuzz.chat.service;

public class ChatRateLimitException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ChatRateLimitException(String message) {
		super(message);
	}
}