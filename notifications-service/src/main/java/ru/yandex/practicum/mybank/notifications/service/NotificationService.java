package ru.yandex.practicum.mybank.notifications.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;
import ru.yandex.practicum.mybank.notifications.entity.Notification;
import ru.yandex.practicum.mybank.notifications.repository.NotificationRepository;

import java.time.LocalDateTime;

@Service
public class NotificationService {

	private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

	private final NotificationRepository notificationRepository;

	public NotificationService(NotificationRepository notificationRepository) {
		this.notificationRepository = notificationRepository;
	}

	public void createNotification(NotificationMessage message) {
		validateMessage(message);
		Notification notification = new Notification(
				message.recipientLogin(),
				message.type(),
				message.message(),
				LocalDateTime.now()
		);
		Notification saved = notificationRepository.save(notification);
		log.info("Notification created: recipient={}, type={}, message={}",
				saved.getRecipientLogin(), saved.getType(), saved.getMessage());
	}

	private void validateMessage(NotificationMessage message) {
		if (message.recipientLogin() == null || message.recipientLogin().isBlank()) {
			throw new IllegalArgumentException("recipientLogin must not be blank");
		}
		if (message.type() == null || message.type().isBlank()) {
			throw new IllegalArgumentException("type must not be blank");
		}
		if (message.message() == null || message.message().isBlank()) {
			throw new IllegalArgumentException("message must not be blank");
		}
	}

}
