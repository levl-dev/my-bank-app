package ru.yandex.practicum.mybank.cash.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.mybank.cash.client.AccountsClient;
import ru.yandex.practicum.mybank.cash.client.NotificationsClient;
import ru.yandex.practicum.mybank.cash.dto.AccountResponse;
import ru.yandex.practicum.mybank.cash.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.cash.dto.MoneyOperationRequest;
import ru.yandex.practicum.mybank.cash.entity.CashOperation;
import ru.yandex.practicum.mybank.cash.repository.CashOperationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CashServiceTest {

	private static final String LOGIN = "user1";
	private static final BigDecimal AMOUNT_100 = new BigDecimal("100.00");
	private static final BigDecimal AMOUNT_50 = new BigDecimal("50.00");

	@Mock
	private AccountsClient accountsClient;

	@Mock
	private NotificationsClient notificationsClient;

	@Mock
	private CashOperationRepository cashOperationRepository;

	@InjectMocks
	private CashService cashService;

	@Test
	void depositShouldCallAccountsClientDeposit() {
		AccountResponse accountResponse = accountResponse(AMOUNT_100);
		when(accountsClient.deposit(eq(LOGIN), eq(new MoneyOperationRequest(AMOUNT_100))))
				.thenReturn(accountResponse);

		cashService.deposit(LOGIN, AMOUNT_100);

		verify(accountsClient).deposit(LOGIN, new MoneyOperationRequest(AMOUNT_100));
	}

	@Test
	void depositShouldSaveCashOperation() {
		when(accountsClient.deposit(eq(LOGIN), eq(new MoneyOperationRequest(AMOUNT_100))))
				.thenReturn(accountResponse(AMOUNT_100));

		cashService.deposit(LOGIN, AMOUNT_100);

		ArgumentCaptor<CashOperation> operationCaptor = ArgumentCaptor.forClass(CashOperation.class);
		verify(cashOperationRepository).save(operationCaptor.capture());
		CashOperation operation = operationCaptor.getValue();
		assertEquals(LOGIN, operation.getLogin());
		assertEquals("DEPOSIT", operation.getType());
		assertEquals(AMOUNT_100, operation.getAmount());
		assertNotNull(operation.getCreatedAt());
	}

	@Test
	void depositShouldSendNotification() {
		when(accountsClient.deposit(eq(LOGIN), eq(new MoneyOperationRequest(AMOUNT_100))))
				.thenReturn(accountResponse(AMOUNT_100));

		cashService.deposit(LOGIN, AMOUNT_100);

		verify(notificationsClient).createNotification(new CreateNotificationRequest(
				LOGIN,
				"CASH_DEPOSIT",
				"Deposit completed: " + AMOUNT_100
		));
	}

	@Test
	void withdrawShouldCallAccountsClientWithdraw() {
		AccountResponse accountResponse = accountResponse(AMOUNT_50);
		when(accountsClient.withdraw(eq(LOGIN), eq(new MoneyOperationRequest(AMOUNT_50))))
				.thenReturn(accountResponse);

		cashService.withdraw(LOGIN, AMOUNT_50);

		verify(accountsClient).withdraw(LOGIN, new MoneyOperationRequest(AMOUNT_50));
	}

	@Test
	void withdrawShouldSaveCashOperation() {
		when(accountsClient.withdraw(eq(LOGIN), eq(new MoneyOperationRequest(AMOUNT_50))))
				.thenReturn(accountResponse(AMOUNT_50));

		cashService.withdraw(LOGIN, AMOUNT_50);

		ArgumentCaptor<CashOperation> operationCaptor = ArgumentCaptor.forClass(CashOperation.class);
		verify(cashOperationRepository).save(operationCaptor.capture());
		CashOperation operation = operationCaptor.getValue();
		assertEquals(LOGIN, operation.getLogin());
		assertEquals("WITHDRAW", operation.getType());
		assertEquals(AMOUNT_50, operation.getAmount());
		assertNotNull(operation.getCreatedAt());
	}

	@Test
	void withdrawShouldSendNotification() {
		when(accountsClient.withdraw(eq(LOGIN), eq(new MoneyOperationRequest(AMOUNT_50))))
				.thenReturn(accountResponse(AMOUNT_50));

		cashService.withdraw(LOGIN, AMOUNT_50);

		verify(notificationsClient).createNotification(new CreateNotificationRequest(
				LOGIN,
				"CASH_WITHDRAW",
				"Withdraw completed: " + AMOUNT_50
		));
	}

	private AccountResponse accountResponse(BigDecimal balance) {
		return new AccountResponse(1L, LOGIN, "User One", LocalDate.of(1990, 1, 1), balance, 0L);
	}

}
