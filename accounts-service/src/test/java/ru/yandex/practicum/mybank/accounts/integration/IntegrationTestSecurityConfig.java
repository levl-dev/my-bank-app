package ru.yandex.practicum.mybank.accounts.integration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

@Configuration
@Profile("integration-test")
public class IntegrationTestSecurityConfig {

	@Bean
	@Primary
	JwtDecoder integrationTestJwtDecoder() {
		return token -> Jwt.withTokenValue(token)
				.header("alg", "none")
				.claim("preferred_username", "user1")
				.build();
	}

}
