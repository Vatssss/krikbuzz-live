
package com.krikbuzz.chat.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.krikbuzz.chat.dto.ChatRequest;
import com.krikbuzz.chat.entity.ChatMessage;
import com.krikbuzz.chat.repository.ChatMessageRepository;
import com.krikbuzz.chat.service.ChatService;
import com.krikbuzz.match.service.MatchService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/matches/{id}/chat")
@Validated
public class ChatController {

	private final ChatService chatService;
	private final ChatMessageRepository chatMessageRepository;
	private final MatchService matchService;

	public ChatController(
			ChatService chatService,
			ChatMessageRepository chatMessageRepository,
			MatchService matchService) {
		this.chatService = chatService;
		this.chatMessageRepository = chatMessageRepository;
		this.matchService = matchService;
	}

	@GetMapping
	public List<ChatMessage> getMessages(@PathVariable("id") String matchId) {

		matchService.getMatch(matchId);

		List<ChatMessage> messages = chatMessageRepository.findByMatchIdOrderByCreatedAtAsc(matchId);

		int start = Math.max(0, messages.size() - 100);

		return messages.subList(start, messages.size());
	}

	@PostMapping
	public ChatMessage sendMessage(
			@PathVariable("id") String matchId,
			@Valid @RequestBody ChatRequest request,
			Authentication authentication) {

		return chatService.sendMessage(
				matchId,
				authentication.getName(),
				request);
	}
}
