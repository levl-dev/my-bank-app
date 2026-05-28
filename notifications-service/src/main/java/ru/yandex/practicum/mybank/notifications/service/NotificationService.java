package ru.yandex.practicum.mybank.notifications.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.mybank.notifications.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.notifications.dto.NotificationResponse;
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

	public NotificationResponse createNotification(CreateNotificationRequest request) {
		validateRequest(request);
		Notification notification = new Notification(
				request.recipientLogin(),
				request.type(),
				request.message(),
				LocalDateTime.now()
		);
		Notification saved = notificationRepository.save(notification);
		log.info("Notification created: recipient={}, type={}, message={}",
				saved.getRecipientLogin(), saved.getType(), saved.getMessage());
		return NotificationResponse.from(saved);
	}

	private void validateRequest(CreateNotificationRequest request) {
		if (request.recipientLogin() == null || request.recipientLogin().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "recipientLogin must not be blank");
		}
		if (request.type() == null || request.type().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "type must not be blank");
		}
		if (request.message() == null || request.message().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "message must not be blank");
		}
	}

}
