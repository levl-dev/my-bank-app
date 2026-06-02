package ru.yandex.practicum.mybank.transfer.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.mybank.transfer.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.transfer.entity.OperationStatus;
import ru.yandex.practicum.mybank.transfer.entity.TransferOperation;
import ru.yandex.practicum.mybank.transfer.repository.TransferOperationRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransferOperationStateService {

	private final TransferOperationRepository transferOperationRepository;
	private final OutboxService outboxService;

	public TransferOperationStateService(
			TransferOperationRepository transferOperationRepository,
			OutboxService outboxService
	) {
		this.transferOperationRepository = transferOperationRepository;
		this.outboxService = outboxService;
	}

	@Transactional
	public TransferOperation createPendingOperation(String fromLogin, String toLogin, BigDecimal amount) {
		LocalDateTime now = LocalDateTime.now();
		TransferOperation operation = new TransferOperation(
				fromLogin, toLogin, amount, OperationStatus.PENDING, now, now
		);
		return transferOperationRepository.save(operation);
	}

	@Transactional
	public void completeOperationAndSaveOutbox(
			TransferOperation operation,
			CreateNotificationRequest sentNotification,
			CreateNotificationRequest receivedNotification
	) {
		operation.setStatus(OperationStatus.COMPLETED);
		operation.setUpdatedAt(LocalDateTime.now());
		transferOperationRepository.save(operation);
		outboxService.saveNotificationEvent(
				sentNotification.type(),
				sentNotification
		);
		outboxService.saveNotificationEvent(
				receivedNotification.type(),
				receivedNotification
		);
	}

	@Transactional
	public void failOperation(TransferOperation operation) {
		operation.setStatus(OperationStatus.FAILED);
		operation.setUpdatedAt(LocalDateTime.now());
		transferOperationRepository.save(operation);
	}

}
