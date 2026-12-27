package com.krikbuzz.chat.service;

public class ChatModerationException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ChatModerationException(String message) {
		super(message);
	}
}