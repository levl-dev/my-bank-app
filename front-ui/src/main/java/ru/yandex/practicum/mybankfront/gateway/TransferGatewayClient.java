package ru.yandex.practicum.mybankfront.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.yandex.practicum.mybankfront.gateway.dto.AccountResponse;
import ru.yandex.practicum.mybankfront.gateway.dto.TransferRequest;

import java.math.BigDecimal;

@Component
public class TransferGatewayClient {

	private final RestClient gatewayRestClient;
	private final String userLogin;

	public TransferGatewayClient(
			RestClient gatewayRestClient,
			@Value("${app.dev.user-login}") String userLogin
	) {
		this.gatewayRestClient = gatewayRestClient;
		this.userLogin = userLogin;
	}

	public AccountResponse transfer(String toLogin, BigDecimal amount) {
		return gatewayRestClient.post()
				.uri("/api/transfer/transfer")
				.header("X-User-Login", userLogin)
				.contentType(MediaType.APPLICATION_JSON)
				.body(new TransferRequest(toLogin, amount))
				.retrieve()
				.body(AccountResponse.class);
	}

}
