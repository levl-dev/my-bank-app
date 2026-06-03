package ru.yandex.practicum.mybank.transfer.contract;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.OAuth2AccessToken;

import java.time.Instant;

@Configuration
@Profile("contract-test")
public class ContractTestOAuth2Config {

	private static final String TEST_TOKEN = "test-token";

	@Bean
	@Primary
	OAuth2AuthorizedClientManager contractTestOAuth2AuthorizedClientManager(
			ClientRegistrationRepository clientRegistrationRepository
	) {
		return authorizeRequest -> {
			var registration = clientRegistrationRepository.findByRegistrationId("transfer-service");
			var accessToken = new OAuth2AccessToken(
					OAuth2AccessToken.TokenType.BEARER,
					TEST_TOKEN,
					Instant.now(),
					Instant.now().plusSeconds(3600)
			);
			return new OAuth2AuthorizedClient(registration, "transfer-service", accessToken);
		};
	}

}
