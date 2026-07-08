package ru.yandex.practicum.mybank.notification.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationMessageSerializationTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void shouldSerializeAndDeserializeNotificationMessage() throws Exception {
		NotificationMessage original = new NotificationMessage(
				"user1", "CASH_DEPOSIT", "Deposit completed: 200"
		);

		byte[] jsonBytes = objectMapper.writeValueAsBytes(original);
		JsonNode json = objectMapper.readTree(jsonBytes);
		NotificationMessage restored = objectMapper.readValue(jsonBytes, NotificationMessage.class);

		assertEquals(Set.of("recipientLogin", "type", "message"),
				objectMapper.convertValue(json, java.util.Map.class).keySet());
		assertEquals("user1", json.get("recipientLogin").asText());
		assertEquals("CASH_DEPOSIT", json.get("type").asText());
		assertEquals("Deposit completed: 200", json.get("message").asText());
		assertEquals(original, restored);
	}
}
