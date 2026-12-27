package com.krikbuzz.match.dto;

import java.time.Instant;
import java.time.ZoneOffset;
import com.krikbuzz.match.entity.Ball;

public record BallEvent(String type, String matchId, Long seq, int innings, int overNumber, int ballNumber, int runs,
		int batterRuns, int extras, String extraType, boolean wicket, boolean legal, Instant createdAt) {
	public static BallEvent from(Ball ball) {
		var createdAt = ball.getCreatedAt();
		return new BallEvent("ball", ball.getMatchId(), ball.getSeq(), ball.getInnings(), ball.getOverNumber(),
				ball.getBallNumber(), ball.getRuns(), ball.getBatterRuns(), ball.getExtras(), ball.getExtraType(),
				ball.isWicket(), ball.isLegal(), createdAt != null ? createdAt.toInstant(ZoneOffset.UTC) : null);
	}
}