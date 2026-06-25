package ru.yandex.practicum.mybank.notifications.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.mybank.notifications.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.notifications.dto.NotificationResponse;
import ru.yandex.practicum.mybank.notifications.entity.Notification;
import ru.yandex.practicum.mybank.notifications.repository.NotificationRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

	private static final String LOGIN = "user1";
	private static final String TYPE = "TEST_TYPE";
	private static final String MESSAGE = "Test message";

	@Mock
	private NotificationRepository notificationRepository;

	@InjectMocks
	private NotificationService notificationService;

	@Test
	void createShouldSaveNotification() {
		CreateNotificationRequest request = new CreateNotificationRequest(LOGIN, TYPE, MESSAGE);
		when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> {
			Notification notification = invocation.getArgument(0);
			notification.setId(1L);
			return notification;
		});

		NotificationResponse response = notificationService.createNotification(request);

		verify(notificationRepository).save(any(Notification.class));
		assertEquals(LOGIN, response.recipientLogin());
		assertEquals(TYPE, response.type());
		assertEquals(MESSAGE, response.message());
	}

	@Test
	void createShouldSetCreatedAt() {
		CreateNotificationRequest request = new CreateNotificationRequest(LOGIN, TYPE, MESSAGE);
		when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

		notificationService.createNotification(request);

		ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
		verify(notificationRepository).save(notificationCaptor.capture());
		assertNotNull(notificationCaptor.getValue().getCreatedAt());
	}

	@Test
	void createShouldFailWhenRecipientLoginIsBlank() {
		ResponseStatusException exception = assertThrowsBadRequest(
				new CreateNotificationRequest(" ", TYPE, MESSAGE)
		);

		assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
	}

	@Test
	void createShouldFailWhenTypeIsBlank() {
		ResponseStatusException exception = assertThrowsBadRequest(
				new CreateNotificationRequest(LOGIN, " ", MESSAGE)
		);

		assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
	}

	@Test
	void createShouldFailWhenMessageIsBlank() {
		ResponseStatusException exception = assertThrowsBadRequest(
				new CreateNotificationRequest(LOGIN, TYPE, " ")
		);

		assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
	}

	private ResponseStatusException assertThrowsBadRequest(CreateNotificationRequest request) {
		return org.junit.jupiter.api.Assertions.assertThrows(
				ResponseStatusException.class,
				() -> notificationService.createNotification(request)
		);
	}

}
