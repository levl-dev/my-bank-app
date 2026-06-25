package ru.yandex.practicum.mybankfront.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import ru.yandex.practicum.mybankfront.security.OAuth2AccessTokenProvider;

@RestController
public class SystemController {

	private final RestClient gatewayRestClient;
	private final OAuth2AccessTokenProvider accessTokenProvider;

	public SystemController(RestClient gatewayRestClient, OAuth2AccessTokenProvider accessTokenProvider) {
		this.gatewayRestClient = gatewayRestClient;
		this.accessTokenProvider = accessTokenProvider;
	}

	@GetMapping("/system")
	public String system() {
		String response = gatewayRestClient.get()
				.uri("/api/accounts/ping")
				.header("Authorization", "Bearer " + accessTokenProvider.getAccessToken())
				.retrieve()
				.body(String.class);
		return "front-ui -> gateway -> accounts-service: " + response;
	}

}
