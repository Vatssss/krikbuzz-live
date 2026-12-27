package com.krikbuzz.ai.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.krikbuzz.ai.entity.Commentary;
import com.krikbuzz.ai.repository.CommentaryRepository;
import com.krikbuzz.match.service.MatchService;

@RestController
@RequestMapping("/api/matches/{matchId}/commentary")
public class CommentaryController {

	private final CommentaryRepository commentaryRepository;
	private final MatchService matchService;

	public CommentaryController(CommentaryRepository commentaryRepository, MatchService matchService) {
		this.commentaryRepository = commentaryRepository;
		this.matchService = matchService;
	}

	@GetMapping
	public List<Commentary> getCommentary(@PathVariable String matchId) {

		matchService.getMatch(matchId);

		return commentaryRepository.findByMatchIdOrderByBallSeqDesc(matchId).stream().limit(50).toList();
	}
}