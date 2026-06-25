package ru.yandex.practicum.mybank.notifications.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class KeycloakJwtAuthenticationConverter {

	private KeycloakJwtAuthenticationConverter() {
	}

	public static JwtAuthenticationConverter create() {
		JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
		converter.setJwtGrantedAuthoritiesConverter(new RealmRolesConverter());
		return converter;
	}

	private static final class RealmRolesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

		@Override
		@SuppressWarnings("unchecked")
		public Collection<GrantedAuthority> convert(Jwt jwt) {
			Map<String, Object> realmAccess = jwt.getClaim("realm_access");
			if (realmAccess == null) {
				return List.of();
			}
			Object roles = realmAccess.get("roles");
			if (!(roles instanceof Collection<?> roleCollection)) {
				return List.of();
			}
			return roleCollection.stream()
					.map(Object::toString)
					.map(role -> new SimpleGrantedAuthority("ROLE_" + role))
					.collect(Collectors.toList());
		}

	}

}
