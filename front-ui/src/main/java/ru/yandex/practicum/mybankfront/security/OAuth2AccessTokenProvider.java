package ru.yandex.practicum.mybankfront.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class OAuth2AccessTokenProvider {

	private static final String CLIENT_REGISTRATION_ID = "keycloak";

	private final OAuth2AuthorizedClientService authorizedClientService;

	public OAuth2AccessTokenProvider(OAuth2AuthorizedClientService authorizedClientService) {
		this.authorizedClientService = authorizedClientService;
	}

	public String getAccessToken() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not authenticated");
		}

		OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
				CLIENT_REGISTRATION_ID,
				authentication.getName()
		);
		if (authorizedClient == null || authorizedClient.getAccessToken() == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Access token not found");
		}
		return authorizedClient.getAccessToken().getTokenValue();
	}

}
