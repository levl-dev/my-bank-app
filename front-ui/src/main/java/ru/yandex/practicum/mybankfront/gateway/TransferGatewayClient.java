package ru.yandex.practicum.mybankfront.gateway;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.yandex.practicum.mybankfront.gateway.dto.AccountResponse;
import ru.yandex.practicum.mybankfront.gateway.dto.TransferRequest;
import ru.yandex.practicum.mybankfront.security.CurrentUserProvider;

import java.math.BigDecimal;

@Component
public class TransferGatewayClient {

	private final RestClient gatewayRestClient;
	private final CurrentUserProvider currentUserProvider;

	public TransferGatewayClient(RestClient gatewayRestClient, CurrentUserProvider currentUserProvider) {
		this.gatewayRestClient = gatewayRestClient;
		this.currentUserProvider = currentUserProvider;
	}

	public AccountResponse transfer(String toLogin, BigDecimal amount) {
		return gatewayRestClient.post()
				.uri("/api/transfer/transfer")
				.header("X-User-Login", currentUserProvider.getCurrentUserLogin())
				.contentType(MediaType.APPLICATION_JSON)
				.body(new TransferRequest(toLogin, amount))
				.retrieve()
				.body(AccountResponse.class);
	}

}
