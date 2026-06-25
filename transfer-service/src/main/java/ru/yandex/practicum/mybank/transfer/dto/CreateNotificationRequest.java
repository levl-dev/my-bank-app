package ru.yandex.practicum.mybank.transfer.dto;

public record CreateNotificationRequest(
		String recipientLogin,
		String type,
		String message
) {
}
