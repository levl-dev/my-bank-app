package ru.yandex.practicum.mybank.transfer.service;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.mybank.transfer.dto.AccountResponse;
import ru.yandex.practicum.mybank.transfer.dto.AccountsTransferRequest;
import ru.yandex.practicum.mybank.transfer.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.transfer.entity.TransferOperation;

import java.math.BigDecimal;

@Service
public class TransferService {

	private static final String EVENT_TRANSFER_SENT = "TRANSFER_SENT";
	private static final String EVENT_TRANSFER_RECEIVED = "TRANSFER_RECEIVED";

	private final TransferRemoteService transferRemoteService;
	private final TransferOperationStateService transferOperationStateService;

	public TransferService(
			TransferRemoteService transferRemoteService,
			TransferOperationStateService transferOperationStateService
	) {
		this.transferRemoteService = transferRemoteService;
		this.transferOperationStateService = transferOperationStateService;
	}

	public AccountResponse transfer(String fromLogin, String toLogin, BigDecimal amount) {
		TransferOperation operation = transferOperationStateService.createPendingOperation(fromLogin, toLogin, amount);
		AccountsTransferRequest request = new AccountsTransferRequest(fromLogin, toLogin, amount);
		AccountResponse account;
		try {
			account = transferRemoteService.transferInAccounts(request);
		} catch (RuntimeException exception) {
			transferOperationStateService.failOperation(operation);
			throw exception;
		}
		transferOperationStateService.completeOperationAndSaveOutbox(
				operation,
				new CreateNotificationRequest(
						fromLogin,
						EVENT_TRANSFER_SENT,
						"Transfer sent to " + toLogin + ": " + amount
				),
				new CreateNotificationRequest(
						toLogin,
						EVENT_TRANSFER_RECEIVED,
						"Transfer received from " + fromLogin + ": " + amount
				)
		);
		return account;
	}

}
