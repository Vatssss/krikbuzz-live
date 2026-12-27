package com.krikbuzz.chat.service;

import org.springframework.stereotype.Service;

import com.krikbuzz.ai.service.AiClient;

@Service
public class ChatModerationService {

	private final AiClient aiClient;

	public ChatModerationService(AiClient aiClient) {
		this.aiClient = aiClient;
	}

	public boolean isAllowed(String message) {

		try {
			String result = aiClient.ask("""
					You are a chat moderation classifier for a public cricket
					discussion platform.

					Reject content containing threats, targeted harassment,
					hateful or discriminatory abuse, or severe personal attacks.

					Allow normal cricket banter, criticism of players' performance,
					disagreements, and ordinary informal language.

					Return exactly one word: ALLOW or REJECT.
					""", "Classify this chat message:\n" + message);

			return result.trim().equalsIgnoreCase("ALLOW");

		} catch (Exception exception) {
			// Preserve basic moderation if the AI provider is unavailable.
			String normalized = message.toLowerCase();

			return !normalized.contains("kill yourself") && !normalized.contains("racial slur")
					&& !normalized.contains("threaten to kill");
		}
	}
}