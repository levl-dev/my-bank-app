package ru.yandex.practicum.mybank.notifications.dto;

import ru.yandex.practicum.mybank.notifications.entity.Notification;

import java.time.LocalDateTime;

public record NotificationResponse(
		Long id,
		String recipientLogin,
		String type,
		String message,
		LocalDateTime createdAt
) {

	public static NotificationResponse from(Notification notification) {
		return new NotificationResponse(
				notification.getId(),
				notification.getRecipientLogin(),
				notification.getType(),
				notification.getMessage(),
				notification.getCreatedAt()
		);
	}

}
