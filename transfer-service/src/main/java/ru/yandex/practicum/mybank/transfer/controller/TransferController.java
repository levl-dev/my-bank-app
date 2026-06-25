package ru.yandex.practicum.mybank.transfer.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.mybank.transfer.dto.AccountResponse;
import ru.yandex.practicum.mybank.transfer.dto.TransferRequest;
import ru.yandex.practicum.mybank.transfer.service.TransferService;

@RestController
public class TransferController {

	private final TransferService transferService;

	public TransferController(TransferService transferService) {
		this.transferService = transferService;
	}

	@PostMapping("/transfer")
	public AccountResponse transfer(
			@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody TransferRequest request
	) {
		return transferService.transfer(getLogin(jwt), request.toLogin(), request.amount());
	}

	private String getLogin(Jwt jwt) {
		return jwt.getClaimAsString("preferred_username");
	}

}
