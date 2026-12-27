package com.krikbuzz.match.repository;

import com.krikbuzz.match.entity.Ball;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BallRepository extends JpaRepository<Ball, Long> {

	List<Ball> findByMatchIdAndSeqGreaterThanOrderBySeqAsc(String matchId, Long seq);

	long countByMatchId(String matchId);

	List<Ball> findByMatchIdOrderBySeqAsc(String matchId);
}