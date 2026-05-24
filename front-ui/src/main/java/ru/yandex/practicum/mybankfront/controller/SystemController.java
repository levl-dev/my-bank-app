package ru.yandex.practicum.mybankfront.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class SystemController {

	private final RestClient gatewayRestClient;

	public SystemController(RestClient gatewayRestClient) {
		this.gatewayRestClient = gatewayRestClient;
	}

	@GetMapping("/system")
	public String system() {
		String response = gatewayRestClient.get()
				.uri("/api/accounts/ping")
				.retrieve()
				.body(String.class);
		return "front-ui -> gateway -> accounts-service: " + response;
	}

}
