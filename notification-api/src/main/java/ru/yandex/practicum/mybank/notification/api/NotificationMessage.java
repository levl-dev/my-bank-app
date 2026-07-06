package ru.yandex.practicum.mybank.notification.api;

public record NotificationMessage(
		String recipientLogin,
		String type,
		String message
) {
}
