package ru.yandex.practicum.mybank.transfer.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.mybank.transfer.client.AccountsClient;
import ru.yandex.practicum.mybank.transfer.client.NotificationsClient;
import ru.yandex.practicum.mybank.transfer.dto.AccountResponse;
import ru.yandex.practicum.mybank.transfer.dto.AccountsTransferRequest;
import ru.yandex.practicum.mybank.transfer.dto.CreateNotificationRequest;

@Service
public class TransferRemoteService {

	private static final Logger log = LoggerFactory.getLogger(TransferRemoteService.class);

	private final AccountsClient accountsClient;
	private final NotificationsClient notificationsClient;

	public TransferRemoteService(AccountsClient accountsClient, NotificationsClient notificationsClient) {
		this.accountsClient = accountsClient;
		this.notificationsClient = notificationsClient;
	}

	@CircuitBreaker(name = "accounts-service", fallbackMethod = "transferInAccountsFallback")
	public AccountResponse transferInAccounts(AccountsTransferRequest request) {
		return accountsClient.transfer(request);
	}

	@CircuitBreaker(name = "notifications-service", fallbackMethod = "sendNotificationFallback")
	public void sendNotification(CreateNotificationRequest request) {
		notificationsClient.createNotification(request);
	}

	public AccountResponse transferInAccountsFallback(AccountsTransferRequest request, Throwable throwable) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Transfer is temporarily unavailable", throwable);
	}

	public void sendNotificationFallback(CreateNotificationRequest request, Throwable throwable) {
		log.warn("Notification delivery failed for recipient={}, type={}: {}",
				request.recipientLogin(), request.type(), throwable.getMessage());
		if (throwable instanceof RuntimeException runtimeException) {
			throw runtimeException;
		}
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Notification delivery failed", throwable);
	}

}
