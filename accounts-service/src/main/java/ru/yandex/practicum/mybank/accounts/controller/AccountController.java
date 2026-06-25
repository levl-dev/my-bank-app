package ru.yandex.practicum.mybank.accounts.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
	public AccountResponse getCurrentAccount(@AuthenticationPrincipal Jwt jwt) {
		return AccountResponse.from(accountService.getCurrentAccount(getLogin(jwt)));
	}

	@PutMapping("/me")
	public AccountResponse updateCurrentAccount(
			@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody UpdateAccountRequest request
	) {
		return AccountResponse.from(
				accountService.updateCurrentAccount(getLogin(jwt), request.fullName(), request.birthDate())
		);
	}

	@GetMapping("/transfer-targets")
	public List<OtherAccountResponse> getTransferTargets(@AuthenticationPrincipal Jwt jwt) {
		return accountService.getOtherAccounts(getLogin(jwt));
	}

	private String getLogin(Jwt jwt) {
		return jwt.getClaimAsString("preferred_username");
	}

}
