package ru.yandex.practicum.mybank.accounts.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeycloakJwtAuthenticationConverterTest {

	private final JwtAuthenticationConverter converter = KeycloakJwtAuthenticationConverter.create();

	@Test
	void shouldMapSingleRealmRoleToAuthority() {
		Jwt jwt = jwtWithRoles(List.of("accounts.write"));

		var authorities = authorityNames(converter.convert(jwt));

		assertEquals(List.of("ROLE_accounts.write"), authorities);
	}

	@Test
	void shouldMapMultipleRealmRolesToAuthorities() {
		Jwt jwt = jwtWithRoles(List.of("accounts.read", "accounts.write", "cash.write"));

		var authorities = authorityNames(converter.convert(jwt));

		assertEquals(
				List.of("ROLE_accounts.read", "ROLE_accounts.write", "ROLE_cash.write"),
				authorities
		);
	}

	@Test
	void shouldReturnEmptyAuthoritiesWhenRealmAccessMissing() {
		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "none")
				.claim("sub", "user")
				.build();

		var authorities = authorityNames(converter.convert(jwt));

		assertTrue(authorities.isEmpty());
	}

	@Test
	void shouldReturnEmptyAuthoritiesWhenRolesMissing() {
		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "none")
				.claim("realm_access", Map.of())
				.build();

		var authorities = authorityNames(converter.convert(jwt));

		assertTrue(authorities.isEmpty());
	}

	private static Jwt jwtWithRoles(List<String> roles) {
		return Jwt.withTokenValue("token")
				.header("alg", "none")
				.claim("realm_access", Map.of("roles", roles))
				.build();
	}

	private static List<String> authorityNames(org.springframework.security.core.Authentication authentication) {
		return authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.sorted()
				.toList();
	}

}
