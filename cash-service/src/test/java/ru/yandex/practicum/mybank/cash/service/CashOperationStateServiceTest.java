package ru.yandex.practicum.mybank.cash.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.mybank.cash.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.cash.entity.CashOperation;
import ru.yandex.practicum.mybank.cash.entity.OperationStatus;
import ru.yandex.practicum.mybank.cash.repository.CashOperationRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CashOperationStateServiceTest {

	private static final String LOGIN = "user1";
	private static final BigDecimal AMOUNT = new BigDecimal("100.00");

	@Mock
	private CashOperationRepository cashOperationRepository;

	@Mock
	private OutboxService outboxService;

	@InjectMocks
	private CashOperationStateService cashOperationStateService;

	@Test
	void createPendingOperationShouldSavePendingStatus() {
		List<OperationStatus> savedStatuses = new ArrayList<>();
		when(cashOperationRepository.save(any())).thenAnswer(invocation -> {
			CashOperation operation = invocation.getArgument(0);
			savedStatuses.add(operation.getStatus());
			return operation;
		});

		cashOperationStateService.createPendingOperation(LOGIN, "DEPOSIT", AMOUNT);

		assertEquals(List.of(OperationStatus.PENDING), savedStatuses);
	}

	@Test
	void completeOperationAndSaveOutboxShouldUpdateStatusAndSaveOutbox() {
		LocalDateTime now = LocalDateTime.now();
		CashOperation operation = new CashOperation(LOGIN, "DEPOSIT", AMOUNT, OperationStatus.PENDING, now, now);
		List<OperationStatus> savedStatuses = new ArrayList<>();
		when(cashOperationRepository.save(any())).thenAnswer(invocation -> {
			CashOperation saved = invocation.getArgument(0);
			savedStatuses.add(saved.getStatus());
			return saved;
		});
		CreateNotificationRequest notification = new CreateNotificationRequest(
				LOGIN, "CASH_DEPOSIT", "Test message"
		);

		cashOperationStateService.completeOperationAndSaveOutbox(operation, "CASH_DEPOSIT", notification);

		assertEquals(List.of(OperationStatus.COMPLETED), savedStatuses);
		verify(outboxService).saveNotificationEvent("CASH_DEPOSIT", notification);
	}

	@Test
	void failOperationShouldUpdateStatusToFailed() {
		LocalDateTime now = LocalDateTime.now();
		CashOperation operation = new CashOperation(LOGIN, "DEPOSIT", AMOUNT, OperationStatus.PENDING, now, now);
		ArgumentCaptor<CashOperation> operationCaptor = ArgumentCaptor.forClass(CashOperation.class);
		when(cashOperationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		cashOperationStateService.failOperation(operation);

		verify(cashOperationRepository).save(operationCaptor.capture());
		assertEquals(OperationStatus.FAILED, operationCaptor.getValue().getStatus());
	}

}
