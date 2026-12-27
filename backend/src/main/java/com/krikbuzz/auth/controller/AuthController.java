package com.krikbuzz.auth.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.krikbuzz.auth.dto.AuthRequest;
import com.krikbuzz.auth.dto.SignupRequest;
import com.krikbuzz.auth.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/signup")
	public Map<String, Object> signup(@RequestBody SignupRequest request) {
		return authService.signup(request.email(), request.password(), request.name());
	}

	@PostMapping("/login")
	public Map<String, Object> login(@RequestBody AuthRequest request) {
		return authService.login(request.email(), request.password());
	}
}