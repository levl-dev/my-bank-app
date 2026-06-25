package ru.yandex.practicum.mybank.accounts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequest(
		@NotBlank String fromLogin,
		@NotBlank String toLogin,
		@NotNull @Positive BigDecimal amount
) {
}
