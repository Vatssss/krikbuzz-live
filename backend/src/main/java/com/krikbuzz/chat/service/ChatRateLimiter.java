
package com.krikbuzz.chat.service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class ChatRateLimiter {

	private static final int MAX_MESSAGES = 5;
	private static final long WINDOW_MS = 10_000;

	private final ConcurrentHashMap<String, Deque<Long>> userMessages = new ConcurrentHashMap<>();

	public synchronized boolean allowMessage(String email) {

		long now = System.currentTimeMillis();

		Deque<Long> timestamps = userMessages.computeIfAbsent(email, key -> new ArrayDeque<>());

		while (!timestamps.isEmpty() && now - timestamps.peekFirst() >= WINDOW_MS) {
			timestamps.pollFirst();
		}

		if (timestamps.size() >= MAX_MESSAGES) {
			return false;
		}

		timestamps.addLast(now);
		return true;
	}
}
