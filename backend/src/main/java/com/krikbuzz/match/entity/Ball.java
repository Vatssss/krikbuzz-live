package com.krikbuzz.match.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "balls", uniqueConstraints = {
		@UniqueConstraint(name = "uk_match_seq", columnNames = { "match_id", "seq" }) })
public class Ball {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "match_id", nullable = false)
	private String matchId;

	@Column(nullable = false)
	private Long seq;

	@Column(name = "match_cycle", nullable = false)
	private Integer matchCycle = 1;

	private Integer innings;

	private Integer overNumber;

	private Integer ballNumber;

	private Integer runs;

	private Integer batterRuns;

	private Integer extras;

	private String extraType;

	private boolean wicket;

	private boolean legal;

	private LocalDateTime createdAt;

	public Ball() {
	}

	public Ball(String matchId, Long seq, Integer matchCycle,
			Integer innings, Integer overNumber, Integer ballNumber,
			Integer runs, Integer batterRuns, Integer extras,
			String extraType, boolean wicket, boolean legal) {

		this.matchId = matchId;
		this.seq = seq;
		this.matchCycle = matchCycle;
		this.innings = innings;
		this.overNumber = overNumber;
		this.ballNumber = ballNumber;
		this.runs = runs;
		this.batterRuns = batterRuns;
		this.extras = extras;
		this.extraType = extraType;
		this.wicket = wicket;
		this.legal = legal;
		this.createdAt = LocalDateTime.now();
	}

	public Integer getMatchCycle() {
		return matchCycle;
	}

	public Long getId() {
		return id;
	}

	public String getMatchId() {
		return matchId;
	}

	public Long getSeq() {
		return seq;
	}

	public Integer getInnings() {
		return innings;
	}

	public Integer getOverNumber() {
		return overNumber;
	}

	public Integer getBallNumber() {
		return ballNumber;
	}

	public Integer getRuns() {
		return runs;
	}

	public Integer getBatterRuns() {
		return batterRuns;
	}

	public Integer getExtras() {
		return extras;
	}

	public String getExtraType() {
		return extraType;
	}

	public boolean isWicket() {
		return wicket;
	}

	public boolean isLegal() {
		return legal;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
}