package ru.yandex.practicum.mybank.transfer.dto;

import java.math.BigDecimal;

public record AccountsTransferRequest(
		String fromLogin,
		String toLogin,
		BigDecimal amount
) {
}
