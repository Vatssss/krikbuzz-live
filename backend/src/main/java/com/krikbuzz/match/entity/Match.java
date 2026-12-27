package com.krikbuzz.match.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
public class Match {

	@Id
	private String id;

	private String teamA;
	private String teamB;

	private String status;

	private LocalDateTime createdAt;

	public Match() {
	}

	public Match(String id, String teamA, String teamB) {
		this.id = id;
		this.teamA = teamA;
		this.teamB = teamB;
		this.status = "LIVE";
		this.createdAt = LocalDateTime.now();
	}

	public String getId() {
		return id;
	}

	public String getTeamA() {
		return teamA;
	}

	public String getTeamB() {
		return teamB;
	}

	public String getStatus() {
		return status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setStatus(String status) {
		this.status = status;
	}
}