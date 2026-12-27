package com.krikbuzz.chat.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.krikbuzz.chat.dto.ChatRequest;
import com.krikbuzz.chat.entity.ChatMessage;
import com.krikbuzz.chat.repository.ChatMessageRepository;
import com.krikbuzz.match.service.MatchService;

@Service
public class ChatService {

	private final ChatMessageRepository chatMessageRepository;
	private final MatchService matchService;
	private final ChatModerationService chatModerationService;
	private final ChatRateLimiter chatRateLimiter;

	public ChatService(ChatMessageRepository chatMessageRepository, MatchService matchService,
			ChatModerationService chatModerationService, ChatRateLimiter chatRateLimiter) {

		this.chatMessageRepository = chatMessageRepository;
		this.matchService = matchService;
		this.chatModerationService = chatModerationService;
		this.chatRateLimiter = chatRateLimiter;
	}

	@Transactional
	public ChatMessage sendMessage(String matchId, String userEmail, ChatRequest request) {

		// 1. Verify that the match exists.
		matchService.getMatch(matchId);

		// 2. Moderate the message before saving.
		if (!chatModerationService.isAllowed(request.text())) {
			throw new ChatModerationException("Message rejected by moderation");
		}

		// 3. Enforce the per-user rate limit.
		if (!chatRateLimiter.allowMessage(userEmail)) {
			throw new ChatRateLimitException("You can send only 5 messages every 10 seconds");
		}

		// 4. Persist the approved message.
		ChatMessage chatMessage = new ChatMessage(matchId, userEmail, request.text().trim());

		return chatMessageRepository.save(chatMessage);
	}
}