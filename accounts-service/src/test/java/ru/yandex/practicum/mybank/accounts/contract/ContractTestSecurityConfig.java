package ru.yandex.practicum.mybank.accounts.contract;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.util.List;
import java.util.Map;

@Configuration
@Profile("contract-test")
public class ContractTestSecurityConfig {

	private static final String TEST_TOKEN = "test-token";

	@Bean
	@Primary
	JwtDecoder contractTestJwtDecoder() {
		return token -> {
			if (!TEST_TOKEN.equals(token)) {
				throw new JwtException("Invalid token");
			}
			return Jwt.withTokenValue(token)
					.header("alg", "none")
					.claim("realm_access", Map.of("roles", List.of("accounts.write")))
					.build();
		};
	}

}
