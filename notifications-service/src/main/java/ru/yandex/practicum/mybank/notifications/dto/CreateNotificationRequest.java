package ru.yandex.practicum.mybank.notifications.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateNotificationRequest(
		@NotBlank String recipientLogin,
		@NotBlank String type,
		@NotBlank String message
) {
}
