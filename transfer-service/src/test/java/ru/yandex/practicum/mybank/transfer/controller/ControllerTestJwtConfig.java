package ru.yandex.practicum.mybank.transfer.controller;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

@TestConfiguration
public class ControllerTestJwtConfig {

	public static final String TEST_TOKEN = "test-token";

	@Bean
	@Primary
	JwtDecoder controllerTestJwtDecoder() {
		return token -> Jwt.withTokenValue(token)
				.header("alg", "none")
				.claim("preferred_username", "ivan")
				.build();
	}

}
