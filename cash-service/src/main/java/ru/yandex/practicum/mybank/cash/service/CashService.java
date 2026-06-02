package ru.yandex.practicum.mybank.cash.service;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.mybank.cash.dto.AccountResponse;
import ru.yandex.practicum.mybank.cash.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.cash.dto.MoneyOperationRequest;
import ru.yandex.practicum.mybank.cash.entity.CashOperation;
import ru.yandex.practicum.mybank.cash.repository.CashOperationRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class CashService {

	private static final String TYPE_DEPOSIT = "DEPOSIT";
	private static final String TYPE_WITHDRAW = "WITHDRAW";
	private static final String NOTIFICATION_DEPOSIT = "CASH_DEPOSIT";
	private static final String NOTIFICATION_WITHDRAW = "CASH_WITHDRAW";

	private final CashRemoteService cashRemoteService;
	private final CashOperationRepository cashOperationRepository;

	public CashService(CashRemoteService cashRemoteService, CashOperationRepository cashOperationRepository) {
		this.cashRemoteService = cashRemoteService;
		this.cashOperationRepository = cashOperationRepository;
	}

	public AccountResponse deposit(String login, BigDecimal amount) {
		MoneyOperationRequest request = new MoneyOperationRequest(amount);
		AccountResponse account = cashRemoteService.depositInAccounts(login, request);
		saveOperation(login, TYPE_DEPOSIT, amount);
		cashRemoteService.sendNotification(new CreateNotificationRequest(
				login,
				NOTIFICATION_DEPOSIT,
				"Deposit completed: " + amount
		));
		return account;
	}

	public AccountResponse withdraw(String login, BigDecimal amount) {
		MoneyOperationRequest request = new MoneyOperationRequest(amount);
		AccountResponse account = cashRemoteService.withdrawInAccounts(login, request);
		saveOperation(login, TYPE_WITHDRAW, amount);
		cashRemoteService.sendNotification(new CreateNotificationRequest(
				login,
				NOTIFICATION_WITHDRAW,
				"Withdraw completed: " + amount
		));
		return account;
	}

	private void saveOperation(String login, String type, BigDecimal amount) {
		cashOperationRepository.save(new CashOperation(login, type, amount, LocalDateTime.now()));
	}

}
