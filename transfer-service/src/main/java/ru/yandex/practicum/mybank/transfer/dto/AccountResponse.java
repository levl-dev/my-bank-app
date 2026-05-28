package ru.yandex.practicum.mybank.transfer.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AccountResponse(
		Long id,
		String login,
		String fullName,
		LocalDate birthDate,
		BigDecimal balance,
		Long version
) {
}
