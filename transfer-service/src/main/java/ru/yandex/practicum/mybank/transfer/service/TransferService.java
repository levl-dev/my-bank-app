package ru.yandex.practicum.mybank.transfer.service;

import org.springframework.stereotype.Service;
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

	private final TransferRemoteService transferRemoteService;
	private final TransferOperationRepository transferOperationRepository;

	public TransferService(
			TransferRemoteService transferRemoteService,
			TransferOperationRepository transferOperationRepository
	) {
		this.transferRemoteService = transferRemoteService;
		this.transferOperationRepository = transferOperationRepository;
	}

	public AccountResponse transfer(String fromLogin, String toLogin, BigDecimal amount) {
		AccountResponse account = transferRemoteService.transferInAccounts(
				new AccountsTransferRequest(fromLogin, toLogin, amount)
		);
		transferOperationRepository.save(new TransferOperation(fromLogin, toLogin, amount, LocalDateTime.now()));
		transferRemoteService.sendNotification(new CreateNotificationRequest(
				fromLogin,
				NOTIFICATION_TRANSFER_SENT,
				"Transfer sent to " + toLogin + ": " + amount
		));
		transferRemoteService.sendNotification(new CreateNotificationRequest(
				toLogin,
				NOTIFICATION_TRANSFER_RECEIVED,
				"Transfer received from " + fromLogin + ": " + amount
		));
		return account;
	}

}
