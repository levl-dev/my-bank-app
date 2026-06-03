package ru.yandex.practicum.mybank.notifications.controller;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.util.List;
import java.util.Map;

@TestConfiguration
public class ControllerTestJwtConfig {

	public static final String TEST_TOKEN = "test-token";

	@Bean
	@Primary
	JwtDecoder controllerTestJwtDecoder() {
		return token -> Jwt.withTokenValue(token)
				.header("alg", "none")
				.claim("realm_access", Map.of("roles", List.of("notifications.write")))
				.build();
	}

}
