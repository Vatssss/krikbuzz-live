
package com.krikbuzz.match.simulator;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import com.krikbuzz.ai.service.CommentaryService;
import com.krikbuzz.match.dto.BallEvent;
import com.krikbuzz.match.entity.Ball;
import com.krikbuzz.match.entity.Match;
import com.krikbuzz.match.repository.BallRepository;
import com.krikbuzz.match.repository.MatchRepository;
import com.krikbuzz.match.redis.BallEventPublisher;

import jakarta.annotation.PostConstruct;

@Component
public class MatchSimulator {

	private final MatchRepository matchRepository;
	private final BallRepository ballRepository;
	private final CommentaryService commentaryService;
	private final BallEventPublisher ballEventPublisher;

	public MatchSimulator(
			MatchRepository matchRepository,
			BallRepository ballRepository,
			BallEventPublisher ballEventPublisher,
			CommentaryService commentaryService) {

		this.matchRepository = matchRepository;
		this.ballRepository = ballRepository;
		this.ballEventPublisher = ballEventPublisher;
		this.commentaryService = commentaryService;
	}

	@PostConstruct
	public void initializeDemoMatch() {
		if (!matchRepository.existsById("demo")) {
			try {
				matchRepository.save(new Match("demo", "India", "Australia"));
			} catch (DataIntegrityViolationException ignored) {
				// Another application instance may have created the demo match first.
			}
		}
	}

	@Scheduled(fixedRate = 3000)
	public void generateBall() {
		if (ballEventPublisher.shouldRunScheduledSimulator()) {
			generateBallForMatch("demo");
		}
	}

	public void simulateOnce(String matchId) {
		if (!ballEventPublisher.shouldRunScheduledSimulator()) {
			throw new IllegalStateException("Another application instance currently owns the simulator lock");
		}
		generateBallForMatch(matchId);
	}

	private synchronized void generateBallForMatch(String matchId) {

		Match match = matchRepository.findById(matchId).orElse(null);

		if (match == null) {
			return;
		}

		List<Ball> allBalls = ballRepository.findByMatchIdOrderBySeqAsc(matchId);

		// Find the latest match cycle.
		int matchCycle = allBalls.stream()
				.map(Ball::getMatchCycle)
				.filter(cycle -> cycle != null)
				.mapToInt(Integer::intValue)
				.max()
				.orElse(1);

		// Start a fresh match after the previous match completes.
		if ("COMPLETED".equals(match.getStatus())) {
			matchCycle++;
			match.setStatus("LIVE");
			matchRepository.save(match);

			System.out.println("Starting demo match cycle #" + matchCycle);
		}

		// Only use deliveries belonging to the current cycle.
		final int activeCycle = matchCycle;

		List<Ball> currentCycleBalls = allBalls.stream()
				.filter(ball -> ball.getMatchCycle() != null
						&& ball.getMatchCycle() == activeCycle)
				.toList();

		List<Ball> firstInnings = currentCycleBalls.stream()
				.filter(ball -> ball.getInnings() == 1)
				.toList();

		List<Ball> secondInnings = currentCycleBalls.stream()
				.filter(ball -> ball.getInnings() == 2)
				.toList();

		long firstLegalBalls = firstInnings.stream()
				.filter(Ball::isLegal)
				.count();

		long secondLegalBalls = secondInnings.stream()
				.filter(Ball::isLegal)
				.count();

		long firstWickets = firstInnings.stream()
				.filter(Ball::isWicket)
				.count();

		long secondWickets = secondInnings.stream()
				.filter(Ball::isWicket)
				.count();

		int firstRuns = firstInnings.stream()
				.mapToInt(Ball::getRuns)
				.sum();

		int secondRuns = secondInnings.stream()
				.mapToInt(Ball::getRuns)
				.sum();

		boolean firstInningsComplete = firstLegalBalls >= 120 || firstWickets >= 10;

		boolean chaseWon = !secondInnings.isEmpty() && secondRuns > firstRuns;

		boolean secondInningsComplete = secondLegalBalls >= 120 || secondWickets >= 10 || chaseWon;

		// Complete this match cycle.
		if (firstInningsComplete && secondInningsComplete) {
			match.setStatus("COMPLETED");
			matchRepository.save(match);

			System.out.println("Match cycle #" + activeCycle + " completed!");
			return;
		}

		int innings = firstInningsComplete ? 2 : 1;

		long legalBallsBefore = innings == 1 ? firstLegalBalls : secondLegalBalls;

		long wicketsBefore = innings == 1 ? firstWickets : secondWickets;

		if (legalBallsBefore >= 120 || wicketsBefore >= 10) {
			return;
		}

		// Sequence remains increasing across all match cycles.
		long seq = allBalls.stream()
				.mapToLong(Ball::getSeq)
				.max()
				.orElse(0L) + 1;

		boolean wide = ThreadLocalRandom.current().nextInt(10) == 0;

		int batterRuns = wide
				? 0
				: ThreadLocalRandom.current().nextInt(7);

		int extras = wide ? 1 : 0;
		int totalRuns = batterRuns + extras;

		boolean legal = !wide;

		boolean wicket = !wide
				&& wicketsBefore < 10
				&& ThreadLocalRandom.current().nextInt(20) == 0;

		int overNumber = (int) (legalBallsBefore / 6);
		int ballNumber = (int) (legalBallsBefore % 6) + 1;

		Ball ball = new Ball(
				matchId,
				seq,
				activeCycle,
				innings,
				overNumber,
				ballNumber,
				totalRuns,
				batterRuns,
				extras,
				wide ? "WIDE" : null,
				wicket,
				legal);

		Ball savedBall = ballRepository.save(ball);

		// Broadcast immediately.
		ballEventPublisher.publish(BallEvent.from(savedBall));

		// Generate AI commentary asynchronously.
		commentaryService.generateCommentary(savedBall);

		// Check whether the chasing team has won.
		if (innings == 2 && secondRuns + totalRuns > firstRuns) {
			match.setStatus("COMPLETED");
			matchRepository.save(match);

			System.out.println("Australia won! Match cycle completed.");
		}

		System.out.println(
				"Generated ball #" + seq
						+ " | Cycle: " + activeCycle
						+ " | Innings: " + innings
						+ " | Over: " + overNumber + "." + ballNumber
						+ " | Runs: " + totalRuns
						+ " | Wicket: " + wicket);
	}
}
