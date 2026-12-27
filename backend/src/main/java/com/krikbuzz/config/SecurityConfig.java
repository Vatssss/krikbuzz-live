
package com.krikbuzz.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.krikbuzz.auth.security.JwtAuthenticationFilter;

@Configuration
public class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	SecurityFilterChain securityFilterChain(
			HttpSecurity http,
			JwtAuthenticationFilter jwtFilter) throws Exception {

		http
				.csrf(csrf -> csrf.disable())

				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

				.exceptionHandling(exception -> exception
						.authenticationEntryPoint(
								new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
						.accessDeniedHandler((request, response, accessDeniedException) ->
								response.sendError(HttpStatus.FORBIDDEN.value(), "Forbidden")))

				.authorizeHttpRequests(auth -> auth
						.requestMatchers(
								"/api/health",
								"/api/auth/**",
								"/ws")
						.permitAll()

						.requestMatchers(HttpMethod.GET, "/api/matches/*/chat")
						.authenticated()

						.requestMatchers(HttpMethod.GET, "/api/matches/**")
						.permitAll()

						.requestMatchers(
								HttpMethod.POST,
								"/api/matches/*/simulate")
						.hasRole("ADMIN")

						.requestMatchers(
								"/api/matches/*/predictions",
								"/api/matches/*/chat",
								"/api/matches/*/ask")
						.authenticated()

						.anyRequest().denyAll())

				.addFilterBefore(
						jwtFilter,
						UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
}
