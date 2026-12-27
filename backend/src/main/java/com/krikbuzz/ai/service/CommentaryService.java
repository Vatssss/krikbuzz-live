package com.krikbuzz.ai.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.krikbuzz.ai.entity.Commentary;
import com.krikbuzz.ai.repository.CommentaryRepository;
import com.krikbuzz.match.entity.Ball;

@Service
public class CommentaryService {

	private static final Logger log = LoggerFactory.getLogger(CommentaryService.class);

	private static final long RATE_LIMIT_COOLDOWN_MS = 15 * 60 * 1000L;

	private final AiClient aiClient;
	private final CommentaryRepository commentaryRepository;

	private volatile long aiRateLimitedUntilMillis = 0;

	public CommentaryService(AiClient aiClient, CommentaryRepository commentaryRepository) {
		this.aiClient = aiClient;
		this.commentaryRepository = commentaryRepository;
	}

	@Async("commentaryExecutor")
	public void generateCommentary(Ball ball) {

		try {
			// Avoid regenerating commentary for an existing delivery.
			if (commentaryRepository.existsByMatchIdAndBallSeq(ball.getMatchId(), ball.getSeq())) {

				log.debug("Commentary already exists for match {} ball {}", ball.getMatchId(), ball.getSeq());

				return;
			}

			String commentary;

			if (System.currentTimeMillis() < aiRateLimitedUntilMillis) {
				commentary = generateFallback(ball);
			} else {
				try {
					commentary = aiClient.ask(buildSystemPrompt(), buildUserPrompt(ball));

					log.info("AI commentary generated for match {} ball {}", ball.getMatchId(), ball.getSeq());

				} catch (Exception exception) {

					if (isRateLimitError(exception)) {
						aiRateLimitedUntilMillis = System.currentTimeMillis() + RATE_LIMIT_COOLDOWN_MS;

						log.warn("Groq rate limit reached. " + "Using local commentary for 15 minutes.");
					} else {
						log.warn("AI unavailable for match {} ball {}. " + "Using local fallback: {}",
								ball.getMatchId(), ball.getSeq(), exception.getMessage());
					}

					commentary = generateFallback(ball);
				}
			}

			// Check again before saving to reduce concurrent duplicates.
			if (commentaryRepository.existsByMatchIdAndBallSeq(ball.getMatchId(), ball.getSeq())) {
				return;
			}

			try {
				Commentary saved = commentaryRepository
						.saveAndFlush(new Commentary(ball.getMatchId(), ball.getSeq(), commentary));

				log.info("COMMENTARY SAVED | Match: {} | Ball: {} | Text: {}", saved.getMatchId(), saved.getBallSeq(),
						saved.getText());

			} catch (DataIntegrityViolationException exception) {
				// A concurrent task may have saved this delivery.
				log.debug("Duplicate commentary ignored for match {} ball {}", ball.getMatchId(), ball.getSeq());
			}

		} catch (Exception exception) {
			log.error("Failed to generate commentary for match {} ball {}: {}", ball.getMatchId(), ball.getSeq(),
					exception.getMessage());
		}
	}

	private String buildSystemPrompt() {
		return """
				You are a factual live cricket commentator.

				Generate exactly ONE short commentary sentence using ONLY
				the supplied delivery data.

				STRICT RULES:
				1. Never invent player names, shots, fielding actions or events.
				2. Never mention a boundary unless batter runs are exactly 4 or 6.
				3. Never assume how a wicket was taken.
				4. Never describe a delivery as a dot ball if it produced extras.
				5. Distinguish batter runs from total runs.
				6. If wicket is true, explicitly mention that a wicket fell.
				7. Do not invent match context or previous deliveries.
				8. Do not claim that a bowler or fielder caused an event
				   unless that information is supplied.

				Keep commentary under 20 words.
				Return only the commentary sentence.
				""";
	}

	private String buildUserPrompt(Ball ball) {
		return """
				Innings: %d
				Over: %d.%d
				Total runs: %d
				Batter runs: %d
				Extras: %d
				Extra type: %s
				Wicket: %s
				Legal delivery: %s
				""".formatted(ball.getInnings(), ball.getOverNumber(), ball.getBallNumber(), ball.getRuns(),
				ball.getBatterRuns(), ball.getExtras(), ball.getExtraType() == null ? "NONE" : ball.getExtraType(),
				ball.isWicket(), ball.isLegal());
	}

	private String generateFallback(Ball ball) {

		int totalRuns = ball.getRuns();
		int batterRuns = ball.getBatterRuns();
		int extras = ball.getExtras();

		if (ball.isWicket()) {
			if (totalRuns > 0) {
				return runText(totalRuns) + " added, and a wicket has fallen.";
			}

			return "A wicket has fallen. No runs added.";
		}

		if (batterRuns == 4) {
			return extras > 0 ? "Four runs from the batter, plus " + runText(extras) + " in extras."
					: "Four runs! A boundary from the batter.";
		}

		if (batterRuns == 6) {
			return extras > 0 ? "Six runs from the batter, plus " + runText(extras) + " in extras."
					: "Six! The batter clears the boundary.";
		}

		if (extras > 0 && batterRuns > 0) {
			return runText(batterRuns) + " off the bat, plus " + runText(extras) + " in extras.";
		}

		if (extras > 0) {
			if ("WIDE".equalsIgnoreCase(ball.getExtraType())) {
				return "Wide delivery. " + runText(extras) + " added.";
			}

			return runText(extras) + " in extras added to the total.";
		}

		if (totalRuns == 0) {
			return "Dot ball. No runs added.";
		}

		return runText(totalRuns) + " added to the total.";
	}

	private String runText(int runs) {
		return runs + (runs == 1 ? " run" : " runs");
	}

	private boolean isRateLimitError(Throwable exception) {

		Throwable current = exception;

		while (current != null) {
			String message = current.getMessage();

			if (message != null) {
				String lower = message.toLowerCase();

				if (lower.contains("429") || lower.contains("too many requests")
						|| lower.contains("rate_limit_exceeded")) {
					return true;
				}
			}

			current = current.getCause();
		}

		return false;
	}
}
