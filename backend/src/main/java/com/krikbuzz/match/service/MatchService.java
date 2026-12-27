package com.krikbuzz.match.service;

import com.krikbuzz.match.entity.Ball;
import com.krikbuzz.match.entity.Match;
import com.krikbuzz.match.repository.BallRepository;
import com.krikbuzz.match.repository.MatchRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MatchService {

	private final MatchRepository matchRepository;
	private final BallRepository ballRepository;

	public MatchService(MatchRepository matchRepository, BallRepository ballRepository) {
		this.matchRepository = matchRepository;
		this.ballRepository = ballRepository;
	}

	public List<Match> getMatches() {
		return matchRepository.findAll();
	}

	public Match getMatch(String id) {
		return matchRepository.findById(id).orElseThrow(() -> new RuntimeException("Match not found"));
	}

	public List<Ball> getBalls(String matchId, Long since) {

		getMatch(matchId);

		return ballRepository.findByMatchIdAndSeqGreaterThanOrderBySeqAsc(matchId, since);
	}

	@Transactional
	public Ball saveBall(Ball ball) {
		return ballRepository.save(ball);
	}

	public long getLastSequence(String matchId) {
		return ballRepository.countByMatchId(matchId);
	}

	public List<Ball> getAllBalls(String matchId) {
		return ballRepository.findByMatchIdOrderBySeqAsc(matchId);
	}
}