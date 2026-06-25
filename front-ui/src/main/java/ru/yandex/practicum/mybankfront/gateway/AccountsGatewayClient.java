package ru.yandex.practicum.mybankfront.gateway;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.yandex.practicum.mybankfront.gateway.dto.AccountResponse;
import ru.yandex.practicum.mybankfront.gateway.dto.OtherAccountResponse;
import ru.yandex.practicum.mybankfront.gateway.dto.UpdateAccountRequest;
import ru.yandex.practicum.mybankfront.security.OAuth2AccessTokenProvider;

import java.time.LocalDate;
import java.util.List;

@Component
public class AccountsGatewayClient {

	private final RestClient gatewayRestClient;
	private final OAuth2AccessTokenProvider accessTokenProvider;

	public AccountsGatewayClient(RestClient gatewayRestClient, OAuth2AccessTokenProvider accessTokenProvider) {
		this.gatewayRestClient = gatewayRestClient;
		this.accessTokenProvider = accessTokenProvider;
	}

	public AccountResponse getCurrentAccount() {
		return gatewayRestClient.get()
				.uri("/api/accounts/me")
				.header("Authorization", bearerToken())
				.retrieve()
				.body(AccountResponse.class);
	}

	public AccountResponse updateCurrentAccount(String fullName, LocalDate birthDate) {
		return gatewayRestClient.put()
				.uri("/api/accounts/me")
				.header("Authorization", bearerToken())
				.contentType(MediaType.APPLICATION_JSON)
				.body(new UpdateAccountRequest(fullName, birthDate))
				.retrieve()
				.body(AccountResponse.class);
	}

	public List<OtherAccountResponse> getTransferTargets() {
		return gatewayRestClient.get()
				.uri("/api/accounts/transfer-targets")
				.header("Authorization", bearerToken())
				.retrieve()
				.body(new ParameterizedTypeReference<>() {
				});
	}

	private String bearerToken() {
		return "Bearer " + accessTokenProvider.getAccessToken();
	}

}
