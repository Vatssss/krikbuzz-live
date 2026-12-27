
package com.krikbuzz.match.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;

import com.krikbuzz.match.dto.ScoreboardResponse;
import com.krikbuzz.match.entity.Ball;
import com.krikbuzz.match.entity.Match;

@Service
public class ScoreboardService {

	private final MatchService matchService;

	public ScoreboardService(MatchService matchService) {
		this.matchService = matchService;
	}

	public ScoreboardResponse getScoreboard(String matchId) {

		Match match = matchService.getMatch(matchId);
		List<Ball> allBalls = matchService.getAllBalls(matchId);

		// Identify the latest match cycle.
		int latestCycle = allBalls.stream()
				.map(Ball::getMatchCycle)
				.filter(cycle -> cycle != null)
				.mapToInt(Integer::intValue)
				.max()
				.orElse(1);

		// Ignore deliveries from previous cycles.
		List<Ball> balls = allBalls.stream()
				.filter(ball -> ball.getMatchCycle() != null
						&& ball.getMatchCycle() == latestCycle)
				.toList();

		Map<Integer, List<Ball>> inningsMap = new TreeMap<>();

		for (Ball ball : balls) {
			inningsMap.computeIfAbsent(
					ball.getInnings(),
					key -> new ArrayList<>()).add(ball);
		}

		List<ScoreboardResponse.InningsScore> scores = new ArrayList<>();

		for (var entry : inningsMap.entrySet()) {

			int inningsNumber = entry.getKey();
			List<Ball> inningsBalls = entry.getValue();

			int runs = 0;
			int wickets = 0;
			long legalBalls = 0;

			for (Ball ball : inningsBalls) {

				runs += ball.getRuns();

				if (ball.isWicket()) {
					wickets++;
				}

				if (ball.isLegal()) {
					legalBalls++;
				}
			}

			String battingTeam = inningsNumber == 1 ? match.getTeamA() : match.getTeamB();

			String overs = (legalBalls / 6) + "." + (legalBalls % 6);

			double runRate = legalBalls == 0
					? 0.0
					: (runs * 6.0) / legalBalls;

			scores.add(
					new ScoreboardResponse.InningsScore(
							inningsNumber,
							battingTeam,
							runs,
							wickets,
							legalBalls,
							overs,
							Math.round(runRate * 100.0) / 100.0));
		}

		return new ScoreboardResponse(
				match.getId(),
				match.getTeamA(),
				match.getTeamB(),
				match.getStatus(),
				scores);
	}
}
