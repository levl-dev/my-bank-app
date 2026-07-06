package ru.yandex.practicum.mybank.notifications.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;

@Component
public class NotificationListener {

	private final NotificationService notificationService;

	public NotificationListener(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@KafkaListener(topics = "${app.kafka.notification-topic:bank.notifications}")
	public void onNotification(NotificationMessage message) {
		notificationService.createNotification(message);
	}
}
