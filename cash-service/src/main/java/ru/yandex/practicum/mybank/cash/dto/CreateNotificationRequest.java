package ru.yandex.practicum.mybank.cash.dto;

public record CreateNotificationRequest(
		String recipientLogin,
		String type,
		String message
) {
}
