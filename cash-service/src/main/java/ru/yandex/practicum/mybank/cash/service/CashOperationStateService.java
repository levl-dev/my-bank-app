package ru.yandex.practicum.mybank.cash.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.mybank.cash.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.cash.entity.CashOperation;
import ru.yandex.practicum.mybank.cash.entity.OperationStatus;
import ru.yandex.practicum.mybank.cash.repository.CashOperationRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class CashOperationStateService {

	private final CashOperationRepository cashOperationRepository;
	private final OutboxService outboxService;

	public CashOperationStateService(CashOperationRepository cashOperationRepository, OutboxService outboxService) {
		this.cashOperationRepository = cashOperationRepository;
		this.outboxService = outboxService;
	}

	@Transactional
	public CashOperation createPendingOperation(String login, String type, BigDecimal amount) {
		LocalDateTime now = LocalDateTime.now();
		CashOperation operation = new CashOperation(login, type, amount, OperationStatus.PENDING, now, now);
		return cashOperationRepository.save(operation);
	}

	@Transactional
	public void completeOperationAndSaveOutbox(
			CashOperation operation,
			String eventType,
			CreateNotificationRequest notificationRequest
	) {
		operation.setStatus(OperationStatus.COMPLETED);
		operation.setUpdatedAt(LocalDateTime.now());
		cashOperationRepository.save(operation);
		outboxService.saveNotificationEvent(eventType, notificationRequest);
	}

	@Transactional
	public void failOperation(CashOperation operation) {
		operation.setStatus(OperationStatus.FAILED);
		operation.setUpdatedAt(LocalDateTime.now());
		cashOperationRepository.save(operation);
	}

}
