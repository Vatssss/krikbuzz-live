package com.krikbuzz.match.controller;

import com.krikbuzz.match.entity.Ball;
import com.krikbuzz.match.entity.Match;
import com.krikbuzz.match.service.MatchService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches")
@CrossOrigin(origins = "http://localhost:5173")
public class MatchController {

	private final MatchService matchService;

	public MatchController(MatchService matchService) {
		this.matchService = matchService;
	}

	@GetMapping
	public List<Match> getMatches() {
		return matchService.getMatches();
	}

	@GetMapping("/{id}/balls")
	public Map<String, List<Ball>> getBalls(@PathVariable String id, @RequestParam(defaultValue = "0") Long since) {
		return Map.of("balls", matchService.getBalls(id, since));
	}
}