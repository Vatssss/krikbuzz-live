package com.krikbuzz.prediction.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.krikbuzz.prediction.dto.LeaderboardEntry;
import com.krikbuzz.prediction.dto.PredictionRequest;
import com.krikbuzz.prediction.entity.Prediction;
import com.krikbuzz.prediction.service.PredictionService;

@RestController
@RequestMapping("/api/matches/{id}")
public class PredictionController {

	private final PredictionService predictionService;

	public PredictionController(PredictionService predictionService) {
		this.predictionService = predictionService;
	}

	@PostMapping("/predictions")
	public Prediction submit(@PathVariable String id, @RequestBody PredictionRequest request, Principal principal) {
		return predictionService.submit(id, principal.getName(), request);
	}

	@GetMapping("/leaderboard")
	public List<LeaderboardEntry> leaderboard(@PathVariable String id) {
		return predictionService.getLeaderboard(id);
	}
}