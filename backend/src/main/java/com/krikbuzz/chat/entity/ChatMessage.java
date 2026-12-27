
package com.krikbuzz.chat.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String matchId;

	@Column(nullable = false)
	private String userEmail;

	@Column(nullable = false, length = 500)
	private String text;

	private Instant createdAt = Instant.now();

	protected ChatMessage() {
	}

	public ChatMessage(String matchId, String userEmail, String text) {
		this.matchId = matchId;
		this.userEmail = userEmail;
		this.text = text;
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

	public String getText() {
		return text;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
