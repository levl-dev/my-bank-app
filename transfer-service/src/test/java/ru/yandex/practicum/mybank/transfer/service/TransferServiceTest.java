package ru.yandex.practicum.mybank.transfer.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.mybank.transfer.dto.AccountResponse;
import ru.yandex.practicum.mybank.transfer.dto.AccountsTransferRequest;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;
import ru.yandex.practicum.mybank.transfer.entity.OperationStatus;
import ru.yandex.practicum.mybank.transfer.metrics.TransferMetrics;
import ru.yandex.practicum.mybank.transfer.entity.TransferOperation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

	private static final String FROM_LOGIN = "user1";
	private static final String TO_LOGIN = "user2";
	private static final BigDecimal AMOUNT_50 = new BigDecimal("50.00");

	@Mock
	private TransferRemoteService transferRemoteService;

	@Mock
	private TransferOperationStateService transferOperationStateService;

	@Mock
	private TransferMetrics transferMetrics;

	@InjectMocks
	private TransferService transferService;

	@Test
	void transferShouldCreatePendingOperationAndCallAccountsService() {
		AccountsTransferRequest request = new AccountsTransferRequest(FROM_LOGIN, TO_LOGIN, AMOUNT_50);
		TransferOperation pendingOperation = pendingOperation();
		when(transferOperationStateService.createPendingOperation(FROM_LOGIN, TO_LOGIN, AMOUNT_50))
				.thenReturn(pendingOperation);
		when(transferRemoteService.transferInAccounts(request)).thenReturn(accountResponse(AMOUNT_50));

		transferService.transfer(FROM_LOGIN, TO_LOGIN, AMOUNT_50);

		verify(transferOperationStateService).createPendingOperation(FROM_LOGIN, TO_LOGIN, AMOUNT_50);
		verify(transferRemoteService).transferInAccounts(request);
		verify(transferOperationStateService).completeOperationAndSaveOutbox(
				pendingOperation,
				new NotificationMessage(
						FROM_LOGIN,
						"TRANSFER_SENT",
						"Transfer sent to " + TO_LOGIN + ": " + AMOUNT_50
				),
				new NotificationMessage(
						TO_LOGIN,
						"TRANSFER_RECEIVED",
						"Transfer received from " + FROM_LOGIN + ": " + AMOUNT_50
				)
		);
	}

	@Test
	void transferShouldFailOperationWhenRemoteCallFails() {
		AccountsTransferRequest request = new AccountsTransferRequest(FROM_LOGIN, TO_LOGIN, AMOUNT_50);
		TransferOperation pendingOperation = pendingOperation();
		when(transferOperationStateService.createPendingOperation(FROM_LOGIN, TO_LOGIN, AMOUNT_50))
				.thenReturn(pendingOperation);
		when(transferRemoteService.transferInAccounts(request))
				.thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "accounts unavailable"));

		assertThrows(ResponseStatusException.class, () -> transferService.transfer(FROM_LOGIN, TO_LOGIN, AMOUNT_50));

		verify(transferOperationStateService).createPendingOperation(FROM_LOGIN, TO_LOGIN, AMOUNT_50);
		verify(transferOperationStateService).failOperation(pendingOperation);
		verify(transferOperationStateService, never()).completeOperationAndSaveOutbox(any(), any(), any());
		verify(transferMetrics).recordFailedTransfer(FROM_LOGIN, TO_LOGIN);
	}

	@Test
	void transferShouldNotFailOperationWhenCompleteFails() {
		AccountsTransferRequest request = new AccountsTransferRequest(FROM_LOGIN, TO_LOGIN, AMOUNT_50);
		TransferOperation pendingOperation = pendingOperation();
		when(transferOperationStateService.createPendingOperation(FROM_LOGIN, TO_LOGIN, AMOUNT_50))
				.thenReturn(pendingOperation);
		when(transferRemoteService.transferInAccounts(request)).thenReturn(accountResponse(AMOUNT_50));
		doThrow(new RuntimeException("outbox save failed"))
				.when(transferOperationStateService)
				.completeOperationAndSaveOutbox(any(), any(), any());

		assertThrows(RuntimeException.class, () -> transferService.transfer(FROM_LOGIN, TO_LOGIN, AMOUNT_50));

		verify(transferOperationStateService, never()).failOperation(any());
		verify(transferMetrics, never()).recordFailedTransfer(any(), any());
	}

	private TransferOperation pendingOperation() {
		LocalDateTime now = LocalDateTime.now();
		return new TransferOperation(FROM_LOGIN, TO_LOGIN, AMOUNT_50, OperationStatus.PENDING, now, now);
	}

	private AccountResponse accountResponse(BigDecimal balance) {
		return new AccountResponse(1L, FROM_LOGIN, "User One", LocalDate.of(1990, 1, 1), balance, 0L);
	}

}
