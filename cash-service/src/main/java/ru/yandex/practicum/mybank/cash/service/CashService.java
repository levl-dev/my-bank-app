package ru.yandex.practicum.mybank.cash.service;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.mybank.cash.dto.AccountResponse;
import ru.yandex.practicum.mybank.cash.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.cash.dto.MoneyOperationRequest;
import ru.yandex.practicum.mybank.cash.entity.CashOperation;

import java.math.BigDecimal;

@Service
public class CashService {

	private static final String TYPE_DEPOSIT = "DEPOSIT";
	private static final String TYPE_WITHDRAW = "WITHDRAW";
	private static final String EVENT_DEPOSIT = "CASH_DEPOSIT";
	private static final String EVENT_WITHDRAW = "CASH_WITHDRAW";

	private final CashRemoteService cashRemoteService;
	private final CashOperationStateService cashOperationStateService;

	public CashService(CashRemoteService cashRemoteService, CashOperationStateService cashOperationStateService) {
		this.cashRemoteService = cashRemoteService;
		this.cashOperationStateService = cashOperationStateService;
	}

	public AccountResponse deposit(String login, BigDecimal amount) {
		CashOperation operation = cashOperationStateService.createPendingOperation(login, TYPE_DEPOSIT, amount);
		MoneyOperationRequest request = new MoneyOperationRequest(amount);
		AccountResponse account;
		try {
			account = cashRemoteService.depositInAccounts(login, request);
		} catch (RuntimeException exception) {
			cashOperationStateService.failOperation(operation);
			throw exception;
		}
		cashOperationStateService.completeOperationAndSaveOutbox(
				operation,
				EVENT_DEPOSIT,
				new CreateNotificationRequest(login, EVENT_DEPOSIT, "Deposit completed: " + amount)
		);
		return account;
	}

	public AccountResponse withdraw(String login, BigDecimal amount) {
		CashOperation operation = cashOperationStateService.createPendingOperation(login, TYPE_WITHDRAW, amount);
		MoneyOperationRequest request = new MoneyOperationRequest(amount);
		AccountResponse account;
		try {
			account = cashRemoteService.withdrawInAccounts(login, request);
		} catch (RuntimeException exception) {
			cashOperationStateService.failOperation(operation);
			throw exception;
		}
		cashOperationStateService.completeOperationAndSaveOutbox(
				operation,
				EVENT_WITHDRAW,
				new CreateNotificationRequest(login, EVENT_WITHDRAW, "Withdraw completed: " + amount)
		);
		return account;
	}

}
