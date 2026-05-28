package ru.yandex.practicum.mybankfront.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.yandex.practicum.mybankfront.gateway.dto.AccountResponse;
import ru.yandex.practicum.mybankfront.gateway.dto.MoneyOperationRequest;

import java.math.BigDecimal;

@Component
public class CashGatewayClient {

	private final RestClient gatewayRestClient;
	private final String userLogin;

	public CashGatewayClient(
			RestClient gatewayRestClient,
			@Value("${app.dev.user-login}") String userLogin
	) {
		this.gatewayRestClient = gatewayRestClient;
		this.userLogin = userLogin;
	}

	public AccountResponse deposit(BigDecimal amount) {
		return gatewayRestClient.post()
				.uri("/api/cash/deposit")
				.header("X-User-Login", userLogin)
				.contentType(MediaType.APPLICATION_JSON)
				.body(new MoneyOperationRequest(amount))
				.retrieve()
				.body(AccountResponse.class);
	}

	public AccountResponse withdraw(BigDecimal amount) {
		return gatewayRestClient.post()
				.uri("/api/cash/withdraw")
				.header("X-User-Login", userLogin)
				.contentType(MediaType.APPLICATION_JSON)
				.body(new MoneyOperationRequest(amount))
				.retrieve()
				.body(AccountResponse.class);
	}

}
