package ru.yandex.practicum.mybank.accounts.dto;

import ru.yandex.practicum.mybank.accounts.entity.Account;

public record OtherAccountResponse(String login, String fullName) {

	public static OtherAccountResponse from(Account account) {
		return new OtherAccountResponse(account.getLogin(), account.getFullName());
	}

}
