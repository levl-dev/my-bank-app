package ru.yandex.practicum.mybankfront.gateway;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.yandex.practicum.mybankfront.gateway.dto.AccountResponse;
import ru.yandex.practicum.mybankfront.gateway.dto.MoneyOperationRequest;
import ru.yandex.practicum.mybankfront.security.CurrentUserProvider;

import java.math.BigDecimal;

@Component
public class CashGatewayClient {

	private final RestClient gatewayRestClient;
	private final CurrentUserProvider currentUserProvider;

	public CashGatewayClient(RestClient gatewayRestClient, CurrentUserProvider currentUserProvider) {
		this.gatewayRestClient = gatewayRestClient;
		this.currentUserProvider = currentUserProvider;
	}

	public AccountResponse deposit(BigDecimal amount) {
		return gatewayRestClient.post()
				.uri("/api/cash/deposit")
				.header("X-User-Login", currentUserProvider.getCurrentUserLogin())
				.contentType(MediaType.APPLICATION_JSON)
				.body(new MoneyOperationRequest(amount))
				.retrieve()
				.body(AccountResponse.class);
	}

	public AccountResponse withdraw(BigDecimal amount) {
		return gatewayRestClient.post()
				.uri("/api/cash/withdraw")
				.header("X-User-Login", currentUserProvider.getCurrentUserLogin())
				.contentType(MediaType.APPLICATION_JSON)
				.body(new MoneyOperationRequest(amount))
				.retrieve()
				.body(AccountResponse.class);
	}

}
