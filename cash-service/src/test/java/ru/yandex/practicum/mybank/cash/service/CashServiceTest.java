package ru.yandex.practicum.mybank.cash.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.mybank.cash.dto.AccountResponse;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;
import ru.yandex.practicum.mybank.cash.dto.MoneyOperationRequest;
import ru.yandex.practicum.mybank.cash.entity.CashOperation;
import ru.yandex.practicum.mybank.cash.entity.OperationStatus;
import ru.yandex.practicum.mybank.cash.metrics.CashMetrics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CashServiceTest {

	private static final String LOGIN = "user1";
	private static final BigDecimal AMOUNT_100 = new BigDecimal("100.00");
	private static final BigDecimal AMOUNT_50 = new BigDecimal("50.00");

	@Mock
	private CashRemoteService cashRemoteService;

	@Mock
	private CashOperationStateService cashOperationStateService;

	@Mock
	private CashMetrics cashMetrics;

	@InjectMocks
	private CashService cashService;

	@Test
	void depositShouldCreatePendingOperationAndCallAccountsService() {
		CashOperation pendingOperation = pendingOperation("DEPOSIT", AMOUNT_100);
		when(cashOperationStateService.createPendingOperation(LOGIN, "DEPOSIT", AMOUNT_100))
				.thenReturn(pendingOperation);
		when(cashRemoteService.depositInAccounts(eq(LOGIN), eq(new MoneyOperationRequest(AMOUNT_100))))
				.thenReturn(accountResponse(AMOUNT_100));

		cashService.deposit(LOGIN, AMOUNT_100);

		verify(cashOperationStateService).createPendingOperation(LOGIN, "DEPOSIT", AMOUNT_100);
		verify(cashRemoteService).depositInAccounts(LOGIN, new MoneyOperationRequest(AMOUNT_100));
		verify(cashOperationStateService).completeOperationAndSaveOutbox(
				pendingOperation,
				"CASH_DEPOSIT",
				new NotificationMessage(LOGIN, "CASH_DEPOSIT", "Deposit completed: " + AMOUNT_100)
		);
	}

	@Test
	void depositShouldFailOperationWhenRemoteCallFails() {
		CashOperation pendingOperation = pendingOperation("DEPOSIT", AMOUNT_100);
		when(cashOperationStateService.createPendingOperation(LOGIN, "DEPOSIT", AMOUNT_100))
				.thenReturn(pendingOperation);
		when(cashRemoteService.depositInAccounts(eq(LOGIN), eq(new MoneyOperationRequest(AMOUNT_100))))
				.thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "accounts unavailable"));

		assertThrows(ResponseStatusException.class, () -> cashService.deposit(LOGIN, AMOUNT_100));

		verify(cashOperationStateService).createPendingOperation(LOGIN, "DEPOSIT", AMOUNT_100);
		verify(cashOperationStateService).failOperation(pendingOperation);
		verify(cashOperationStateService, never()).completeOperationAndSaveOutbox(any(), any(), any());
		verify(cashMetrics, never()).recordFailedWithdrawal(any());
	}

	@Test
	void withdrawShouldCreatePendingOperationAndCallAccountsService() {
		CashOperation pendingOperation = pendingOperation("WITHDRAW", AMOUNT_50);
		when(cashOperationStateService.createPendingOperation(LOGIN, "WITHDRAW", AMOUNT_50))
				.thenReturn(pendingOperation);
		when(cashRemoteService.withdrawInAccounts(eq(LOGIN), eq(new MoneyOperationRequest(AMOUNT_50))))
				.thenReturn(accountResponse(AMOUNT_50));

		cashService.withdraw(LOGIN, AMOUNT_50);

		verify(cashOperationStateService).createPendingOperation(LOGIN, "WITHDRAW", AMOUNT_50);
		verify(cashRemoteService).withdrawInAccounts(LOGIN, new MoneyOperationRequest(AMOUNT_50));
		verify(cashOperationStateService).completeOperationAndSaveOutbox(
				pendingOperation,
				"CASH_WITHDRAW",
				new NotificationMessage(LOGIN, "CASH_WITHDRAW", "Withdraw completed: " + AMOUNT_50)
		);
	}

	@Test
	void depositShouldNotFailOperationWhenCompleteFails() {
		CashOperation pendingOperation = pendingOperation("DEPOSIT", AMOUNT_100);
		when(cashOperationStateService.createPendingOperation(LOGIN, "DEPOSIT", AMOUNT_100))
				.thenReturn(pendingOperation);
		when(cashRemoteService.depositInAccounts(eq(LOGIN), eq(new MoneyOperationRequest(AMOUNT_100))))
				.thenReturn(accountResponse(AMOUNT_100));
		doThrow(new RuntimeException("outbox save failed"))
				.when(cashOperationStateService)
				.completeOperationAndSaveOutbox(any(), any(), any());

		assertThrows(RuntimeException.class, () -> cashService.deposit(LOGIN, AMOUNT_100));

		verify(cashOperationStateService, never()).failOperation(any());
	}

	@Test
	void withdrawShouldFailOperationWhenRemoteCallFails() {
		CashOperation pendingOperation = pendingOperation("WITHDRAW", AMOUNT_50);
		when(cashOperationStateService.createPendingOperation(LOGIN, "WITHDRAW", AMOUNT_50))
				.thenReturn(pendingOperation);
		when(cashRemoteService.withdrawInAccounts(eq(LOGIN), eq(new MoneyOperationRequest(AMOUNT_50))))
				.thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "accounts unavailable"));

		assertThrows(ResponseStatusException.class, () -> cashService.withdraw(LOGIN, AMOUNT_50));

		verify(cashOperationStateService).createPendingOperation(LOGIN, "WITHDRAW", AMOUNT_50);
		verify(cashOperationStateService).failOperation(pendingOperation);
		verify(cashOperationStateService, never()).completeOperationAndSaveOutbox(any(), any(), any());
		verify(cashMetrics).recordFailedWithdrawal(LOGIN);
	}

	@Test
	void withdrawShouldNotFailOperationWhenCompleteFails() {
		CashOperation pendingOperation = pendingOperation("WITHDRAW", AMOUNT_50);
		when(cashOperationStateService.createPendingOperation(LOGIN, "WITHDRAW", AMOUNT_50))
				.thenReturn(pendingOperation);
		when(cashRemoteService.withdrawInAccounts(eq(LOGIN), eq(new MoneyOperationRequest(AMOUNT_50))))
				.thenReturn(accountResponse(AMOUNT_50));
		doThrow(new RuntimeException("outbox save failed"))
				.when(cashOperationStateService)
				.completeOperationAndSaveOutbox(any(), any(), any());

		assertThrows(RuntimeException.class, () -> cashService.withdraw(LOGIN, AMOUNT_50));

		verify(cashOperationStateService, never()).failOperation(any());
		verify(cashMetrics, never()).recordFailedWithdrawal(any());
	}

	private CashOperation pendingOperation(String type, BigDecimal amount) {
		LocalDateTime now = LocalDateTime.now();
		return new CashOperation(LOGIN, type, amount, OperationStatus.PENDING, now, now);
	}

	private AccountResponse accountResponse(BigDecimal balance) {
		return new AccountResponse(1L, LOGIN, "User One", LocalDate.of(1990, 1, 1), balance, 0L);
	}

}
