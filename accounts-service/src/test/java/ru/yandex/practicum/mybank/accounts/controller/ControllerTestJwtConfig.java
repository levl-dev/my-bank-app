package ru.yandex.practicum.mybank.accounts.controller;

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
	public static final String TOKEN_WITHOUT_REQUIRED_ROLE = "token-without-required-role";

	@Bean
	@Primary
	JwtDecoder controllerTestJwtDecoder() {
		return token -> {
			if (!TEST_TOKEN.equals(token) && !TOKEN_WITHOUT_REQUIRED_ROLE.equals(token)) {
				throw new IllegalArgumentException("Unexpected token");
			}
			List<String> roles = TEST_TOKEN.equals(token)
					? List.of("accounts.write", "accounts.read")
					: List.of("accounts.read");
			return Jwt.withTokenValue(token)
					.header("alg", "none")
					.claim("preferred_username", "ivan")
					.claim("realm_access", Map.of("roles", roles))
					.build();
		};
	}

}
