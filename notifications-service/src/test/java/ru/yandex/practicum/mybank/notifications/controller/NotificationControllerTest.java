package ru.yandex.practicum.mybank.notifications.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.mybank.notifications.config.SecurityConfig;
import ru.yandex.practicum.mybank.notifications.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.notifications.dto.NotificationResponse;
import ru.yandex.practicum.mybank.notifications.service.NotificationService;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = NotificationController.class)
@Import({SecurityConfig.class, ControllerTestJwtConfig.class})
class NotificationControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private NotificationService notificationService;

	@Test
	void createNotificationShouldCallService() throws Exception {
		NotificationResponse response = new NotificationResponse(
				1L, "ivan", "CASH_DEPOSIT", "Deposit completed", LocalDateTime.of(2026, 1, 1, 12, 0)
		);
		when(notificationService.createNotification(any(CreateNotificationRequest.class))).thenReturn(response);

		mockMvc.perform(post("/internal/notifications")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"recipientLogin":"ivan","type":"CASH_DEPOSIT","message":"Deposit completed"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.recipientLogin").value("ivan"))
				.andExpect(jsonPath("$.type").value("CASH_DEPOSIT"));

		verify(notificationService).createNotification(
				new CreateNotificationRequest("ivan", "CASH_DEPOSIT", "Deposit completed")
		);
	}

	@Test
	void createNotificationShouldReturnBadRequestWhenValidationFails() throws Exception {
		mockMvc.perform(post("/internal/notifications")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"recipientLogin":"","type":"CASH_DEPOSIT","message":"Deposit completed"}
								"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void internalEndpointShouldReturnUnauthorizedWithoutToken() throws Exception {
		mockMvc.perform(post("/internal/notifications")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{\"recipientLogin\":\"ivan\",\"type\":\"CASH_DEPOSIT\",\"message\":\"Deposit completed\"}
								"""))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void internalEndpointShouldReturnForbiddenWithoutRequiredRole() throws Exception {
		mockMvc.perform(post("/internal/notifications")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TOKEN_WITHOUT_REQUIRED_ROLE)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{\"recipientLogin\":\"ivan\",\"type\":\"CASH_DEPOSIT\",\"message\":\"Deposit completed\"}
								"""))
				.andExpect(status().isForbidden());
	}

}
