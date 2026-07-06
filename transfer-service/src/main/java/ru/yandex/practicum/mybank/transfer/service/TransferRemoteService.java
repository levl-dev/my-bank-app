package ru.yandex.practicum.mybank.transfer.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.mybank.transfer.client.AccountsClient;
import ru.yandex.practicum.mybank.transfer.dto.AccountResponse;
import ru.yandex.practicum.mybank.transfer.dto.AccountsTransferRequest;

@Service
public class TransferRemoteService {

	private final AccountsClient accountsClient;

	public TransferRemoteService(AccountsClient accountsClient) {
		this.accountsClient = accountsClient;
	}

	@CircuitBreaker(name = "accounts-service", fallbackMethod = "transferInAccountsFallback")
	public AccountResponse transferInAccounts(AccountsTransferRequest request) {
		return accountsClient.transfer(request);
	}

	public AccountResponse transferInAccountsFallback(AccountsTransferRequest request, Throwable throwable) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Transfer is temporarily unavailable", throwable);
	}

}
