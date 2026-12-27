package com.krikbuzz.ai.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.krikbuzz.ai.dto.AskRequest;
import com.krikbuzz.ai.dto.AskResponse;
import com.krikbuzz.ai.service.AskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/matches/{matchId}/ask")
public class AskController {

	private final AskService askService;

	public AskController(AskService askService) {
		this.askService = askService;
	}

	@PostMapping
	public ResponseEntity<AskResponse> ask(@PathVariable String matchId, @Valid @RequestBody AskRequest request) {

		String answer = askService.ask(matchId, request.question());

		return ResponseEntity.ok(new AskResponse(answer));
	}
}