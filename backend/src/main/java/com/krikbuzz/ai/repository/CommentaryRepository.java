package com.krikbuzz.ai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.krikbuzz.ai.entity.Commentary;

@Repository
public interface CommentaryRepository extends JpaRepository<Commentary, Long> {

	List<Commentary> findByMatchIdOrderByBallSeqDesc(String matchId);

	boolean existsByMatchIdAndBallSeq(String matchId, long ballSeq);
}