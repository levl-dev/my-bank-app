package ru.yandex.practicum.mybankfront.gateway;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.yandex.practicum.mybankfront.gateway.dto.AccountResponse;
import ru.yandex.practicum.mybankfront.gateway.dto.OtherAccountResponse;
import ru.yandex.practicum.mybankfront.gateway.dto.UpdateAccountRequest;
import ru.yandex.practicum.mybankfront.security.CurrentUserProvider;

import java.time.LocalDate;
import java.util.List;

@Component
public class AccountsGatewayClient {

	private final RestClient gatewayRestClient;
	private final CurrentUserProvider currentUserProvider;

	public AccountsGatewayClient(RestClient gatewayRestClient, CurrentUserProvider currentUserProvider) {
		this.gatewayRestClient = gatewayRestClient;
		this.currentUserProvider = currentUserProvider;
	}

	public AccountResponse getCurrentAccount() {
		return gatewayRestClient.get()
				.uri("/api/accounts/me")
				.header("X-User-Login", currentUserProvider.getCurrentUserLogin())
				.retrieve()
				.body(AccountResponse.class);
	}

	public AccountResponse updateCurrentAccount(String fullName, LocalDate birthDate) {
		return gatewayRestClient.put()
				.uri("/api/accounts/me")
				.header("X-User-Login", currentUserProvider.getCurrentUserLogin())
				.contentType(MediaType.APPLICATION_JSON)
				.body(new UpdateAccountRequest(fullName, birthDate))
				.retrieve()
				.body(AccountResponse.class);
	}

	public List<OtherAccountResponse> getTransferTargets() {
		return gatewayRestClient.get()
				.uri("/api/accounts/others")
				.header("X-User-Login", currentUserProvider.getCurrentUserLogin())
				.retrieve()
				.body(new ParameterizedTypeReference<>() {
				});
	}

}
