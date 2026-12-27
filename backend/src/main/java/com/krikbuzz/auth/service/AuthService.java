package com.krikbuzz.auth.service;

import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.krikbuzz.auth.entity.AppUser;
import com.krikbuzz.auth.entity.Role;
import com.krikbuzz.auth.repository.UserRepository;

@Service
public class AuthService {

	private final UserRepository repository;
	private final PasswordEncoder encoder;
	private final JwtService jwtService;

	public AuthService(UserRepository repository, PasswordEncoder encoder, JwtService jwtService) {
		this.repository = repository;
		this.encoder = encoder;
		this.jwtService = jwtService;
	}

	public Map<String, Object> signup(String email, String password, String name) {
		email = email.trim().toLowerCase();

		if (repository.existsByEmail(email)) {
			throw new IllegalArgumentException("Email already registered");
		}

		AppUser user = repository.save(new AppUser(email, encoder.encode(password), name, Role.FAN));

		return createResponse(user);
	}

	public Map<String, Object> login(String email, String password) {
		AppUser user = repository.findByEmail(email.trim().toLowerCase())
				.orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

		if (!encoder.matches(password, user.getPassword())) {
			throw new IllegalArgumentException("Invalid email or password");
		}

		return createResponse(user);
	}

	private Map<String, Object> createResponse(AppUser user) {
		String token = jwtService.generateToken(user.getEmail(), user.getRole().name());

		return Map.of("token", token, "user", Map.of("id", user.getId(), "email", user.getEmail(), "name",
				user.getName(), "role", user.getRole().name()));
	}
}