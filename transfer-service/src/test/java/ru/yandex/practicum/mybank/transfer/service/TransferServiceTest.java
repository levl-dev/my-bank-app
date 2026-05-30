package ru.yandex.practicum.mybank.transfer.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.mybank.transfer.client.AccountsClient;
import ru.yandex.practicum.mybank.transfer.client.NotificationsClient;
import ru.yandex.practicum.mybank.transfer.dto.AccountResponse;
import ru.yandex.practicum.mybank.transfer.dto.AccountsTransferRequest;
import ru.yandex.practicum.mybank.transfer.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.transfer.entity.TransferOperation;
import ru.yandex.practicum.mybank.transfer.repository.TransferOperationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

	private static final String FROM_LOGIN = "user1";
	private static final String TO_LOGIN = "user2";
	private static final BigDecimal AMOUNT_50 = new BigDecimal("50.00");

	@Mock
	private AccountsClient accountsClient;

	@Mock
	private NotificationsClient notificationsClient;

	@Mock
	private TransferOperationRepository transferOperationRepository;

	@InjectMocks
	private TransferService transferService;

	@Test
	void transferShouldCallAccountsClientTransfer() {
		AccountsTransferRequest request = new AccountsTransferRequest(FROM_LOGIN, TO_LOGIN, AMOUNT_50);
		AccountResponse accountResponse = accountResponse(AMOUNT_50);
		when(accountsClient.transfer(request)).thenReturn(accountResponse);

		transferService.transfer(FROM_LOGIN, TO_LOGIN, AMOUNT_50);

		verify(accountsClient).transfer(request);
	}

	@Test
	void transferShouldSaveTransferOperation() {
		AccountsTransferRequest request = new AccountsTransferRequest(FROM_LOGIN, TO_LOGIN, AMOUNT_50);
		when(accountsClient.transfer(request)).thenReturn(accountResponse(AMOUNT_50));

		transferService.transfer(FROM_LOGIN, TO_LOGIN, AMOUNT_50);

		ArgumentCaptor<TransferOperation> operationCaptor = ArgumentCaptor.forClass(TransferOperation.class);
		verify(transferOperationRepository).save(operationCaptor.capture());
		TransferOperation operation = operationCaptor.getValue();
		assertEquals(FROM_LOGIN, operation.getFromLogin());
		assertEquals(TO_LOGIN, operation.getToLogin());
		assertEquals(AMOUNT_50, operation.getAmount());
		assertNotNull(operation.getCreatedAt());
	}

	@Test
	void transferShouldSendNotificationsToSenderAndRecipient() {
		AccountsTransferRequest request = new AccountsTransferRequest(FROM_LOGIN, TO_LOGIN, AMOUNT_50);
		when(accountsClient.transfer(request)).thenReturn(accountResponse(AMOUNT_50));

		transferService.transfer(FROM_LOGIN, TO_LOGIN, AMOUNT_50);

		ArgumentCaptor<CreateNotificationRequest> notificationCaptor =
				ArgumentCaptor.forClass(CreateNotificationRequest.class);
		verify(notificationsClient, org.mockito.Mockito.times(2)).createNotification(notificationCaptor.capture());
		List<CreateNotificationRequest> notifications = notificationCaptor.getAllValues();
		assertEquals(new CreateNotificationRequest(
				FROM_LOGIN,
				"TRANSFER_SENT",
				"Transfer sent to " + TO_LOGIN + ": " + AMOUNT_50
		), notifications.get(0));
		assertEquals(new CreateNotificationRequest(
				TO_LOGIN,
				"TRANSFER_RECEIVED",
				"Transfer received from " + FROM_LOGIN + ": " + AMOUNT_50
		), notifications.get(1));
	}

	private AccountResponse accountResponse(BigDecimal balance) {
		return new AccountResponse(1L, FROM_LOGIN, "User One", LocalDate.of(1990, 1, 1), balance, 0L);
	}

}
