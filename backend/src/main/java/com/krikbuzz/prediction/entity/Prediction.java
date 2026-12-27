
package com.krikbuzz.prediction.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "predictions", uniqueConstraints = @UniqueConstraint(name = "uk_user_match_innings_over_cycle", columnNames = {
		"user_email", "match_id", "match_cycle", "innings", "over_number"
}))
public class Prediction {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String matchId;

	@Column(nullable = false)
	private String userEmail;

	@Column(name = "match_cycle", nullable = false)
	private Integer matchCycle = 1;

	@Column(nullable = false)
	private int innings;

	@Column(name = "over_number", nullable = false)
	private int overNumber;

	@Column(nullable = false)
	private String bucket;

	@Column(nullable = false)
	private Instant createdAt = Instant.now();

	protected Prediction() {
	}

	public Prediction(String matchId, String userEmail, int matchCycle,
			int innings, int overNumber, String bucket) {
		this.matchId = matchId;
		this.userEmail = userEmail;
		this.matchCycle = matchCycle;
		this.innings = innings;
		this.overNumber = overNumber;
		this.bucket = bucket;
	}

	public Long getId() {
		return id;
	}

	public String getMatchId() {
		return matchId;
	}

	public String getUserEmail() {
		return userEmail;
	}

	public Integer getMatchCycle() {
		return matchCycle;
	}

	public int getInnings() {
		return innings;
	}

	public int getOverNumber() {
		return overNumber;
	}

	public String getBucket() {
		return bucket;
	}
}
