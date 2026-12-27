
package com.krikbuzz.prediction.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.krikbuzz.prediction.entity.Prediction;

@Repository
public interface PredictionRepository extends JpaRepository<Prediction, Long> {

	boolean existsByMatchIdAndUserEmailAndMatchCycleAndInningsAndOverNumber(
			String matchId,
			String userEmail,
			int matchCycle,
			int innings,
			int overNumber);

	List<Prediction> findByMatchIdAndMatchCycle(
			String matchId,
			int matchCycle);
}
