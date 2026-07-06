package ru.yandex.practicum.mybank.notifications.service;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NotificationListenerTest {

	@Test
	void listenerShouldDelegateMessageToService() {
		NotificationService service = mock(NotificationService.class);
		NotificationListener listener = new NotificationListener(service);
		NotificationMessage message = new NotificationMessage("ivan", "ACCOUNT_UPDATED", "Account details updated");

		listener.onNotification(message);

		verify(service).createNotification(message);
	}
}
