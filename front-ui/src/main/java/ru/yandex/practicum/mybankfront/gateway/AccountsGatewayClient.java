package ru.yandex.practicum.mybankfront.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.yandex.practicum.mybankfront.gateway.dto.AccountResponse;
import ru.yandex.practicum.mybankfront.gateway.dto.OtherAccountResponse;
import ru.yandex.practicum.mybankfront.gateway.dto.UpdateAccountRequest;

import java.time.LocalDate;
import java.util.List;

@Component
public class AccountsGatewayClient {

	private final RestClient gatewayRestClient;
	private final String userLogin;

	public AccountsGatewayClient(
			RestClient gatewayRestClient,
			@Value("${app.dev.user-login}") String userLogin
	) {
		this.gatewayRestClient = gatewayRestClient;
		this.userLogin = userLogin;
	}

	public AccountResponse getCurrentAccount() {
		return gatewayRestClient.get()
				.uri("/api/accounts/me")
				.header("X-User-Login", userLogin)
				.retrieve()
				.body(AccountResponse.class);
	}

	public AccountResponse updateCurrentAccount(String fullName, LocalDate birthDate) {
		return gatewayRestClient.put()
				.uri("/api/accounts/me")
				.header("X-User-Login", userLogin)
				.contentType(MediaType.APPLICATION_JSON)
				.body(new UpdateAccountRequest(fullName, birthDate))
				.retrieve()
				.body(AccountResponse.class);
	}

	public List<OtherAccountResponse> getTransferTargets() {
		return gatewayRestClient.get()
				.uri("/api/accounts/others")
				.header("X-User-Login", userLogin)
				.retrieve()
				.body(new ParameterizedTypeReference<>() {
				});
	}

}
