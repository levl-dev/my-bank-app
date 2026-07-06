package ru.yandex.practicum.mybank.notifications.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;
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
		NotificationMessage message = new NotificationMessage(LOGIN, TYPE, MESSAGE);
		when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> {
			Notification notification = invocation.getArgument(0);
			notification.setId(1L);
			return notification;
		});

		notificationService.createNotification(message);

		ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
		verify(notificationRepository).save(captor.capture());
		assertEquals(LOGIN, captor.getValue().getRecipientLogin());
		assertEquals(TYPE, captor.getValue().getType());
		assertEquals(MESSAGE, captor.getValue().getMessage());
	}

	@Test
	void createShouldSetCreatedAt() {
		NotificationMessage message = new NotificationMessage(LOGIN, TYPE, MESSAGE);
		when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

		notificationService.createNotification(message);

		ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
		verify(notificationRepository).save(notificationCaptor.capture());
		assertNotNull(notificationCaptor.getValue().getCreatedAt());
	}

	@Test
	void createShouldFailWhenRecipientLoginIsBlank() {
		assertThrowsInvalid(new NotificationMessage(" ", TYPE, MESSAGE));
	}

	@Test
	void createShouldFailWhenTypeIsBlank() {
		assertThrowsInvalid(new NotificationMessage(LOGIN, " ", MESSAGE));
	}

	@Test
	void createShouldFailWhenMessageIsBlank() {
		assertThrowsInvalid(new NotificationMessage(LOGIN, TYPE, " "));
	}

	private void assertThrowsInvalid(NotificationMessage message) {
		org.junit.jupiter.api.Assertions.assertThrows(
				IllegalArgumentException.class,
				() -> notificationService.createNotification(message)
		);
	}

}
