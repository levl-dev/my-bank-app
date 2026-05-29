package ru.yandex.practicum.mybankfront.gateway;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.yandex.practicum.mybankfront.gateway.dto.AccountResponse;
import ru.yandex.practicum.mybankfront.gateway.dto.TransferRequest;
import ru.yandex.practicum.mybankfront.security.OAuth2AccessTokenProvider;

import java.math.BigDecimal;

@Component
public class TransferGatewayClient {

	private final RestClient gatewayRestClient;
	private final OAuth2AccessTokenProvider accessTokenProvider;

	public TransferGatewayClient(RestClient gatewayRestClient, OAuth2AccessTokenProvider accessTokenProvider) {
		this.gatewayRestClient = gatewayRestClient;
		this.accessTokenProvider = accessTokenProvider;
	}

	public AccountResponse transfer(String toLogin, BigDecimal amount) {
		return gatewayRestClient.post()
				.uri("/api/transfer/transfer")
				.header("Authorization", bearerToken())
				.contentType(MediaType.APPLICATION_JSON)
				.body(new TransferRequest(toLogin, amount))
				.retrieve()
				.body(AccountResponse.class);
	}

	private String bearerToken() {
		return "Bearer " + accessTokenProvider.getAccessToken();
	}

}
