package ru.yandex.practicum.mybank.transfer.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mybank.transfer.dto.AccountResponse;
import ru.yandex.practicum.mybank.transfer.dto.AccountsTransferRequest;
import ru.yandex.practicum.mybank.transfer.entity.TransferOperation;
import ru.yandex.practicum.mybank.transfer.metrics.TransferMetrics;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;

import java.math.BigDecimal;

@Service
public class TransferService {
	private static final Logger log = LoggerFactory.getLogger(TransferService.class);

	private static final String EVENT_TRANSFER_SENT = "TRANSFER_SENT";
	private static final String EVENT_TRANSFER_RECEIVED = "TRANSFER_RECEIVED";

	private final TransferRemoteService transferRemoteService;
	private final TransferOperationStateService transferOperationStateService;
	private final TransferMetrics transferMetrics;

	public TransferService(
			TransferRemoteService transferRemoteService,
			TransferOperationStateService transferOperationStateService,
			TransferMetrics transferMetrics
	) {
		this.transferRemoteService = transferRemoteService;
		this.transferOperationStateService = transferOperationStateService;
		this.transferMetrics = transferMetrics;
	}

	public AccountResponse transfer(String fromLogin, String toLogin, BigDecimal amount) {
		log.info("Transfer requested from login={} to login={}, amount={}", fromLogin, toLogin, amount);
		TransferOperation operation = transferOperationStateService.createPendingOperation(fromLogin, toLogin, amount);
		AccountsTransferRequest request = new AccountsTransferRequest(fromLogin, toLogin, amount);
		AccountResponse account;
		try {
			account = transferRemoteService.transferInAccounts(request);
		} catch (RuntimeException exception) {
			log.warn("Transfer rejected from login={} to login={}: {}", fromLogin, toLogin, exception.getMessage());
			log.debug("Transfer failure details from login={} to login={}", fromLogin, toLogin, exception);
			transferOperationStateService.failOperation(operation);
			transferMetrics.recordFailedTransfer(fromLogin, toLogin);
			throw exception;
		}
		transferOperationStateService.completeOperationAndSaveOutbox(
				operation,
				new NotificationMessage(
						fromLogin,
						EVENT_TRANSFER_SENT,
						"Transfer sent to " + toLogin + ": " + amount
				),
				new NotificationMessage(
						toLogin,
						EVENT_TRANSFER_RECEIVED,
						"Transfer received from " + fromLogin + ": " + amount
				)
		);
		log.info("Transfer completed from login={} to login={}, amount={}", fromLogin, toLogin, amount);
		return account;
	}

}
