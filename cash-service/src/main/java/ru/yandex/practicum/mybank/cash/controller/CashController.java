package ru.yandex.practicum.mybank.cash.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.mybank.cash.dto.AccountResponse;
import ru.yandex.practicum.mybank.cash.dto.MoneyOperationRequest;
import ru.yandex.practicum.mybank.cash.service.CashService;

@RestController
public class CashController {

	private final CashService cashService;

	public CashController(CashService cashService) {
		this.cashService = cashService;
	}

	@PostMapping("/deposit")
	public AccountResponse deposit(
			@RequestHeader("X-User-Login") String login,
			@Valid @RequestBody MoneyOperationRequest request
	) {
		return cashService.deposit(login, request.amount());
	}

	@PostMapping("/withdraw")
	public AccountResponse withdraw(
			@RequestHeader("X-User-Login") String login,
			@Valid @RequestBody MoneyOperationRequest request
	) {
		return cashService.withdraw(login, request.amount());
	}

}
