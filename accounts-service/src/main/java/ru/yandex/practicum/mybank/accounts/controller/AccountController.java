package ru.yandex.practicum.mybank.accounts.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.mybank.accounts.dto.AccountResponse;
import ru.yandex.practicum.mybank.accounts.dto.OtherAccountResponse;
import ru.yandex.practicum.mybank.accounts.dto.UpdateAccountRequest;
import ru.yandex.practicum.mybank.accounts.service.AccountService;

import java.util.List;

@RestController
public class AccountController {

	private final AccountService accountService;

	public AccountController(AccountService accountService) {
		this.accountService = accountService;
	}

	@GetMapping("/me")
	public AccountResponse getCurrentAccount(@RequestHeader("X-User-Login") String login) {
		return AccountResponse.from(accountService.getCurrentAccount(login));
	}

	@PutMapping("/me")
	public AccountResponse updateCurrentAccount(
			@RequestHeader("X-User-Login") String login,
			@Valid @RequestBody UpdateAccountRequest request
	) {
		return AccountResponse.from(
				accountService.updateCurrentAccount(login, request.fullName(), request.birthDate())
		);
	}

	@GetMapping("/others")
	public List<OtherAccountResponse> getOtherAccounts(@RequestHeader("X-User-Login") String login) {
		return accountService.getOtherAccounts(login);
	}

}
