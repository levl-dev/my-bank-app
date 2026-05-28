package ru.yandex.practicum.mybankfront.gateway.dto;

import java.math.BigDecimal;

public record MoneyOperationRequest(
		BigDecimal amount
) {
}
