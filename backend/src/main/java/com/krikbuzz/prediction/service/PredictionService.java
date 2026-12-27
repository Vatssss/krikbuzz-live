
package com.krikbuzz.prediction.service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.krikbuzz.match.entity.Ball;
import com.krikbuzz.match.service.MatchService;
import com.krikbuzz.prediction.dto.LeaderboardEntry;
import com.krikbuzz.prediction.dto.PredictionRequest;
import com.krikbuzz.prediction.entity.Prediction;
import com.krikbuzz.prediction.repository.PredictionRepository;

@Service
public class PredictionService {

	private final PredictionRepository predictionRepository;
	private final MatchService matchService;

	private static final List<String> BUCKETS = List.of("0-5", "6-10", "11+");

	public PredictionService(
			PredictionRepository predictionRepository,
			MatchService matchService) {

		this.predictionRepository = predictionRepository;
		this.matchService = matchService;
	}

	@Transactional
	public Prediction submit(
			String matchId,
			String email,
			PredictionRequest request) {

		matchService.getMatch(matchId);

		if (request.innings() < 1 || request.innings() > 2) {
			throw new IllegalArgumentException("Invalid innings");
		}

		if (request.over() < 0 || request.over() >= 20) {
			throw new IllegalArgumentException("Invalid over");
		}

		if (!BUCKETS.contains(request.bucket())) {
			throw new IllegalArgumentException("Invalid prediction bucket");
		}

		List<Ball> balls = matchService.getAllBalls(matchId);

		int matchCycle = getCurrentCycle(balls);

		boolean alreadyPredicted = predictionRepository
				.existsByMatchIdAndUserEmailAndMatchCycleAndInningsAndOverNumber(
						matchId,
						email,
						matchCycle,
						request.innings(),
						request.over());

		if (alreadyPredicted) {
			throw new IllegalArgumentException(
					"You have already predicted this over");
		}

		// An over locks as soon as its first delivery is recorded.
		// This includes wides and other illegal deliveries.
		boolean overStarted = balls.stream()
				.filter(ball -> ball.getMatchCycle() != null
						&& ball.getMatchCycle() == matchCycle)
				.anyMatch(ball -> ball.getInnings() == request.innings()
						&& ball.getOverNumber() == request.over());

		if (overStarted) {
			throw new IllegalArgumentException(
					"Predictions are locked because this over has started");
		}

		return predictionRepository.save(
				new Prediction(
						matchId,
						email,
						matchCycle,
						request.innings(),
						request.over(),
						request.bucket()));
	}

	public List<LeaderboardEntry> getLeaderboard(String matchId) {

		matchService.getMatch(matchId);

		List<Ball> allBalls = matchService.getAllBalls(matchId);

		int matchCycle = getCurrentCycle(allBalls);

		List<Ball> balls = allBalls.stream()
				.filter(ball -> ball.getMatchCycle() != null
						&& ball.getMatchCycle() == matchCycle)
				.toList();

		List<Prediction> predictions = predictionRepository.findByMatchIdAndMatchCycle(
				matchId,
				matchCycle);

		Map<String, int[]> scores = new HashMap<>();

		for (Prediction prediction : predictions) {

			List<Ball> overBalls = balls.stream()
					.filter(ball -> ball.getInnings() == prediction.getInnings()
							&& ball.getOverNumber() == prediction.getOverNumber())
					.toList();

			long legalBalls = overBalls.stream()
					.filter(Ball::isLegal)
					.count();

			// Only completed overs receive points.
			if (legalBalls < 6) {
				continue;
			}

			int actualRuns = overBalls.stream()
					.mapToInt(Ball::getRuns)
					.sum();

			String actualBucket = getBucket(actualRuns);

			int[] score = scores.computeIfAbsent(
					prediction.getUserEmail(),
					key -> new int[3]);

			if (prediction.getBucket().equals(actualBucket)) {
				score[0] += 10;
				score[1]++;
			} else if (areAdjacent(
					prediction.getBucket(),
					actualBucket)) {

				score[0] += 3;
				score[2]++;
			}
		}

		return scores.entrySet().stream()
				.map(entry -> new LeaderboardEntry(
						entry.getKey(),
						entry.getValue()[0],
						entry.getValue()[1],
						entry.getValue()[2]))
				.sorted(
						Comparator.comparingInt(
								LeaderboardEntry::points).reversed())
				.toList();
	}

	private int getCurrentCycle(List<Ball> balls) {
		return balls.stream()
				.map(Ball::getMatchCycle)
				.filter(cycle -> cycle != null)
				.mapToInt(Integer::intValue)
				.max()
				.orElse(1);
	}

	private String getBucket(int runs) {
		if (runs <= 5) {
			return "0-5";
		}

		if (runs <= 10) {
			return "6-10";
		}

		return "11+";
	}

	private boolean areAdjacent(String predicted, String actual) {
		return Math.abs(
				BUCKETS.indexOf(predicted) - BUCKETS.indexOf(actual)) == 1;
	}
}
