package com.krikbuzz.match.dto;

import java.util.List;

public record ScoreboardResponse(String matchId, String teamA, String teamB, String status,
		List<InningsScore> innings) {
	public record InningsScore(int innings, String battingTeam, int runs, int wickets, long legalBalls, String overs,
			double runRate) {
	}
}