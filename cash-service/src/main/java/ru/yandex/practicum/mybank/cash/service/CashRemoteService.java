package ru.yandex.practicum.mybank.cash.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.mybank.cash.client.AccountsClient;
import ru.yandex.practicum.mybank.cash.client.NotificationsClient;
import ru.yandex.practicum.mybank.cash.dto.AccountResponse;
import ru.yandex.practicum.mybank.cash.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.cash.dto.MoneyOperationRequest;

@Service
public class CashRemoteService {

	private static final Logger log = LoggerFactory.getLogger(CashRemoteService.class);

	private final AccountsClient accountsClient;
	private final NotificationsClient notificationsClient;

	public CashRemoteService(AccountsClient accountsClient, NotificationsClient notificationsClient) {
		this.accountsClient = accountsClient;
		this.notificationsClient = notificationsClient;
	}

	@CircuitBreaker(name = "accounts-service", fallbackMethod = "depositInAccountsFallback")
	public AccountResponse depositInAccounts(String login, MoneyOperationRequest request) {
		return accountsClient.deposit(login, request);
	}

	@CircuitBreaker(name = "accounts-service", fallbackMethod = "withdrawInAccountsFallback")
	public AccountResponse withdrawInAccounts(String login, MoneyOperationRequest request) {
		return accountsClient.withdraw(login, request);
	}

	@CircuitBreaker(name = "notifications-service", fallbackMethod = "sendNotificationFallback")
	public void sendNotification(CreateNotificationRequest request) {
		notificationsClient.createNotification(request);
	}

	public AccountResponse depositInAccountsFallback(String login, MoneyOperationRequest request, Throwable throwable) {
		throw accountsUnavailable("Deposit is temporarily unavailable", throwable);
	}

	public AccountResponse withdrawInAccountsFallback(String login, MoneyOperationRequest request, Throwable throwable) {
		throw accountsUnavailable("Withdraw is temporarily unavailable", throwable);
	}

	public void sendNotificationFallback(CreateNotificationRequest request, Throwable throwable) {
		log.warn("Notification delivery failed for recipient={}, type={}: {}",
				request.recipientLogin(), request.type(), throwable.getMessage());
		if (throwable instanceof RuntimeException runtimeException) {
			throw runtimeException;
		}
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Notification delivery failed", throwable);
	}

	private ResponseStatusException accountsUnavailable(String message, Throwable throwable) {
		return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, message, throwable);
	}

}
