package com.krikbuzz.match.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.krikbuzz.match.dto.ScoreboardResponse;
import com.krikbuzz.match.service.ScoreboardService;

@RestController
@RequestMapping("/api/matches")
public class ScoreboardController {

	private final ScoreboardService scoreboardService;

	public ScoreboardController(ScoreboardService scoreboardService) {
		this.scoreboardService = scoreboardService;
	}

	@GetMapping("/{id}/scoreboard")
	public ScoreboardResponse getScoreboard(@PathVariable("id") String matchId) {
		return scoreboardService.getScoreboard(matchId);
	}
}