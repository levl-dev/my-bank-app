package ru.yandex.practicum.mybank.transfer.service;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.mybank.transfer.client.AccountsClient;
import ru.yandex.practicum.mybank.transfer.client.NotificationsClient;
import ru.yandex.practicum.mybank.transfer.dto.AccountResponse;
import ru.yandex.practicum.mybank.transfer.dto.AccountsTransferRequest;
import ru.yandex.practicum.mybank.transfer.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.transfer.entity.TransferOperation;
import ru.yandex.practicum.mybank.transfer.repository.TransferOperationRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransferService {

	private static final String NOTIFICATION_TRANSFER_SENT = "TRANSFER_SENT";
	private static final String NOTIFICATION_TRANSFER_RECEIVED = "TRANSFER_RECEIVED";

	private final AccountsClient accountsClient;
	private final NotificationsClient notificationsClient;
	private final TransferOperationRepository transferOperationRepository;

	public TransferService(
			AccountsClient accountsClient,
			NotificationsClient notificationsClient,
			TransferOperationRepository transferOperationRepository
	) {
		this.accountsClient = accountsClient;
		this.notificationsClient = notificationsClient;
		this.transferOperationRepository = transferOperationRepository;
	}

	public AccountResponse transfer(String fromLogin, String toLogin, BigDecimal amount) {
		AccountResponse account = accountsClient.transfer(new AccountsTransferRequest(fromLogin, toLogin, amount));
		transferOperationRepository.save(new TransferOperation(fromLogin, toLogin, amount, LocalDateTime.now()));
		notificationsClient.createNotification(new CreateNotificationRequest(
				fromLogin,
				NOTIFICATION_TRANSFER_SENT,
				"Transfer sent to " + toLogin + ": " + amount
		));
		notificationsClient.createNotification(new CreateNotificationRequest(
				toLogin,
				NOTIFICATION_TRANSFER_RECEIVED,
				"Transfer received from " + fromLogin + ": " + amount
		));
		return account;
	}

}
