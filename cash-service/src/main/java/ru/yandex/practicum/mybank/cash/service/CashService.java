package ru.yandex.practicum.mybank.cash.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mybank.cash.dto.AccountResponse;
import ru.yandex.practicum.mybank.cash.dto.MoneyOperationRequest;
import ru.yandex.practicum.mybank.cash.entity.CashOperation;
import ru.yandex.practicum.mybank.cash.metrics.CashMetrics;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;

import java.math.BigDecimal;

@Service
public class CashService {
	private static final Logger log = LoggerFactory.getLogger(CashService.class);

	private static final String TYPE_DEPOSIT = "DEPOSIT";
	private static final String TYPE_WITHDRAW = "WITHDRAW";
	private static final String EVENT_DEPOSIT = "CASH_DEPOSIT";
	private static final String EVENT_WITHDRAW = "CASH_WITHDRAW";

	private final CashRemoteService cashRemoteService;
	private final CashOperationStateService cashOperationStateService;
	private final CashMetrics cashMetrics;

	public CashService(CashRemoteService cashRemoteService, CashOperationStateService cashOperationStateService,
			CashMetrics cashMetrics) {
		this.cashRemoteService = cashRemoteService;
		this.cashOperationStateService = cashOperationStateService;
		this.cashMetrics = cashMetrics;
	}

	public AccountResponse deposit(String login, BigDecimal amount) {
		log.info("Deposit requested for login={}, amount={}", login, amount);
		CashOperation operation = cashOperationStateService.createPendingOperation(login, TYPE_DEPOSIT, amount);
		MoneyOperationRequest request = new MoneyOperationRequest(amount);
		AccountResponse account;
		try {
			account = cashRemoteService.depositInAccounts(login, request);
		} catch (RuntimeException exception) {
			log.error("Deposit failed for login={}", login, exception);
			cashOperationStateService.failOperation(operation);
			throw exception;
		}
		cashOperationStateService.completeOperationAndSaveOutbox(
				operation,
				EVENT_DEPOSIT,
				new NotificationMessage(login, EVENT_DEPOSIT, "Deposit completed: " + amount)
		);
		log.info("Deposit completed for login={}, amount={}", login, amount);
		return account;
	}

	public AccountResponse withdraw(String login, BigDecimal amount) {
		log.info("Withdrawal requested for login={}, amount={}", login, amount);
		CashOperation operation = cashOperationStateService.createPendingOperation(login, TYPE_WITHDRAW, amount);
		MoneyOperationRequest request = new MoneyOperationRequest(amount);
		AccountResponse account;
		try {
			account = cashRemoteService.withdrawInAccounts(login, request);
		} catch (RuntimeException exception) {
			log.warn("Withdrawal rejected for login={}: {}", login, exception.getMessage());
			log.debug("Withdrawal failure details for login={}", login, exception);
			cashOperationStateService.failOperation(operation);
			cashMetrics.recordFailedWithdrawal(login);
			throw exception;
		}
		cashOperationStateService.completeOperationAndSaveOutbox(
				operation,
				EVENT_WITHDRAW,
				new NotificationMessage(login, EVENT_WITHDRAW, "Withdraw completed: " + amount)
		);
		log.info("Withdrawal completed for login={}, amount={}", login, amount);
		return account;
	}

}
