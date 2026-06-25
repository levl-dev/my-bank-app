package ru.yandex.practicum.mybank.cash.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
			@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody MoneyOperationRequest request
	) {
		return cashService.deposit(getLogin(jwt), request.amount());
	}

	@PostMapping("/withdraw")
	public AccountResponse withdraw(
			@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody MoneyOperationRequest request
	) {
		return cashService.withdraw(getLogin(jwt), request.amount());
	}

	private String getLogin(Jwt jwt) {
		return jwt.getClaimAsString("preferred_username");
	}

}
