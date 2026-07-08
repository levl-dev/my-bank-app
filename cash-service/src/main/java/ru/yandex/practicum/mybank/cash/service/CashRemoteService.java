package ru.yandex.practicum.mybank.cash.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.mybank.cash.client.AccountsClient;
import ru.yandex.practicum.mybank.cash.dto.AccountResponse;
import ru.yandex.practicum.mybank.cash.dto.MoneyOperationRequest;

@Service
public class CashRemoteService {

	private final AccountsClient accountsClient;

	public CashRemoteService(AccountsClient accountsClient) {
		this.accountsClient = accountsClient;
	}

	@CircuitBreaker(name = "accounts-service", fallbackMethod = "depositInAccountsFallback")
	public AccountResponse depositInAccounts(String login, MoneyOperationRequest request) {
		return accountsClient.deposit(login, request);
	}

	@CircuitBreaker(name = "accounts-service", fallbackMethod = "withdrawInAccountsFallback")
	public AccountResponse withdrawInAccounts(String login, MoneyOperationRequest request) {
		return accountsClient.withdraw(login, request);
	}

	public AccountResponse depositInAccountsFallback(String login, MoneyOperationRequest request, Throwable throwable) {
		throw accountsUnavailable("Deposit is temporarily unavailable", throwable);
	}

	public AccountResponse withdrawInAccountsFallback(String login, MoneyOperationRequest request, Throwable throwable) {
		throw accountsUnavailable("Withdraw is temporarily unavailable", throwable);
	}

	private ResponseStatusException accountsUnavailable(String message, Throwable throwable) {
		return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, message, throwable);
	}

}
