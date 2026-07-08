package ru.yandex.practicum.mybank.notifications.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;

@Component
public class NotificationListener {
	private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

	private final NotificationService notificationService;

	public NotificationListener(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@KafkaListener(topics = "${app.kafka.notification-topic:bank.notifications}")
	public void onNotification(NotificationMessage message) {
		log.info("Notification received: recipient={}, type={}", message.recipientLogin(), message.type());
		notificationService.createNotification(message);
	}
}
