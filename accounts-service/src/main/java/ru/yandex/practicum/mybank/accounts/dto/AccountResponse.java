package ru.yandex.practicum.mybank.accounts.dto;

import ru.yandex.practicum.mybank.accounts.entity.Account;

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

	public static AccountResponse from(Account account) {
		return new AccountResponse(
				account.getId(),
				account.getLogin(),
				account.getFullName(),
				account.getBirthDate(),
				account.getBalance(),
				account.getVersion()
		);
	}

}
