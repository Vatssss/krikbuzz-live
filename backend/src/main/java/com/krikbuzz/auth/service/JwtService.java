package com.krikbuzz.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final Key key;

	public JwtService(@Value("${app.jwt.secret}") String secret) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	public String generateToken(String email, String role) {
		long now = System.currentTimeMillis();

		return Jwts.builder().subject(email).claim("role", role).issuedAt(new Date(now))
				.expiration(new Date(now + 24 * 60 * 60 * 1000)).signWith(key).compact();
	}

	public String extractEmail(String token) {
		return Jwts.parser().verifyWith((javax.crypto.SecretKey) key).build().parseSignedClaims(token).getPayload()
				.getSubject();
	}

	public boolean isValid(String token) {
		try {
			extractEmail(token);
			return true;
		} catch (Exception exception) {
			return false;
		}
	}
}