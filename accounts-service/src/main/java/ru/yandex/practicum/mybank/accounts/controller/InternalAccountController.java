package ru.yandex.practicum.mybank.accounts.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.mybank.accounts.dto.AccountResponse;
import ru.yandex.practicum.mybank.accounts.dto.MoneyOperationRequest;
import ru.yandex.practicum.mybank.accounts.dto.TransferRequest;
import ru.yandex.practicum.mybank.accounts.service.AccountService;

@RestController
@RequestMapping("/internal/accounts")
public class InternalAccountController {

	private final AccountService accountService;

	public InternalAccountController(AccountService accountService) {
		this.accountService = accountService;
	}

	@PostMapping("/{login}/deposit")
	public AccountResponse deposit(
			@PathVariable String login,
			@Valid @RequestBody MoneyOperationRequest request
	) {
		return AccountResponse.from(accountService.deposit(login, request.amount()));
	}

	@PostMapping("/{login}/withdraw")
	public AccountResponse withdraw(
			@PathVariable String login,
			@Valid @RequestBody MoneyOperationRequest request
	) {
		return AccountResponse.from(accountService.withdraw(login, request.amount()));
	}

	@PostMapping("/transfer")
	public AccountResponse transfer(@Valid @RequestBody TransferRequest request) {
		return AccountResponse.from(
				accountService.transfer(request.fromLogin(), request.toLogin(), request.amount())
		);
	}

}
