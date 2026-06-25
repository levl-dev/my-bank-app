package ru.yandex.practicum.mybankfront.gateway;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.yandex.practicum.mybankfront.gateway.dto.AccountResponse;
import ru.yandex.practicum.mybankfront.gateway.dto.MoneyOperationRequest;
import ru.yandex.practicum.mybankfront.security.OAuth2AccessTokenProvider;

import java.math.BigDecimal;

@Component
public class CashGatewayClient {

	private final RestClient gatewayRestClient;
	private final OAuth2AccessTokenProvider accessTokenProvider;

	public CashGatewayClient(RestClient gatewayRestClient, OAuth2AccessTokenProvider accessTokenProvider) {
		this.gatewayRestClient = gatewayRestClient;
		this.accessTokenProvider = accessTokenProvider;
	}

	public AccountResponse deposit(BigDecimal amount) {
		return gatewayRestClient.post()
				.uri("/api/cash/deposit")
				.header("Authorization", bearerToken())
				.contentType(MediaType.APPLICATION_JSON)
				.body(new MoneyOperationRequest(amount))
				.retrieve()
				.body(AccountResponse.class);
	}

	public AccountResponse withdraw(BigDecimal amount) {
		return gatewayRestClient.post()
				.uri("/api/cash/withdraw")
				.header("Authorization", bearerToken())
				.contentType(MediaType.APPLICATION_JSON)
				.body(new MoneyOperationRequest(amount))
				.retrieve()
				.body(AccountResponse.class);
	}

	private String bearerToken() {
		return "Bearer " + accessTokenProvider.getAccessToken();
	}

}
