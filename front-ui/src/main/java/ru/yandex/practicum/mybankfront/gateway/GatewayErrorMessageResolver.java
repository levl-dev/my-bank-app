package ru.yandex.practicum.mybankfront.gateway;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientResponseException;

@Component
public class GatewayErrorMessageResolver {

	private final ObjectMapper objectMapper;

	public GatewayErrorMessageResolver(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	public String resolve(RestClientResponseException exception) {
		String body = exception.getResponseBodyAsString();
		if (!body.isBlank()) {
			try {
				JsonNode root = objectMapper.readTree(body);
				JsonNode message = root.get("message");
				if (message != null && !message.asText().isBlank()) {
					return message.asText();
				}
			} catch (Exception ignored) {
			}
		}
		return exception.getStatusText();
	}

}
