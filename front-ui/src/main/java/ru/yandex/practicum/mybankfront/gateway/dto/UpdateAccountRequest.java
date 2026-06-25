package ru.yandex.practicum.mybankfront.gateway.dto;

import java.time.LocalDate;

public record UpdateAccountRequest(
		String fullName,
		LocalDate birthDate
) {
}
