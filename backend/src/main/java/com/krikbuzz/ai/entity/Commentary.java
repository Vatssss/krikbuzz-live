package com.krikbuzz.ai.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "commentaries", uniqueConstraints = @UniqueConstraint(columnNames = { "match_id", "ball_seq" }))
public class Commentary {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "match_id", nullable = false)
	private String matchId;

	@Column(name = "ball_seq", nullable = false)
	private Long ballSeq;

	@Column(nullable = false, length = 500)
	private String text;

	@Column(nullable = false)
	private Instant createdAt = Instant.now();

	protected Commentary() {
	}

	public Commentary(String matchId, Long ballSeq, String text) {
		this.matchId = matchId;
		this.ballSeq = ballSeq;
		this.text = text;
	}

	public Long getId() {
		return id;
	}

	public String getMatchId() {
		return matchId;
	}

	public Long getBallSeq() {
		return ballSeq;
	}

	public String getText() {
		return text;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}