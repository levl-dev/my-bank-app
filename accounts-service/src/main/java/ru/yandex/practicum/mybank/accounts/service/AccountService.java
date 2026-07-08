package ru.yandex.practicum.mybank.accounts.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.mybank.accounts.dto.OtherAccountResponse;
import ru.yandex.practicum.mybank.accounts.entity.Account;
import ru.yandex.practicum.mybank.accounts.repository.AccountRepository;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
public class AccountService {
	private static final Logger log = LoggerFactory.getLogger(AccountService.class);

	private final AccountRepository accountRepository;
	private final OutboxService outboxService;

	public AccountService(AccountRepository accountRepository, OutboxService outboxService) {
		this.accountRepository = accountRepository;
		this.outboxService = outboxService;
	}

	public Account getCurrentAccount(String login) {
		return accountRepository.findByLogin(login)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
	}

	@Transactional
	public Account updateCurrentAccount(String login, String fullName, LocalDate birthDate) {
		log.debug("Updating account profile for login={}", login);
		validateAccountData(fullName, birthDate);
		Account account = getCurrentAccount(login);
		account.setFullName(fullName);
		account.setBirthDate(birthDate);
		Account saved = accountRepository.save(account);
		outboxService.saveNotificationEvent(
				"ACCOUNT_UPDATED",
				new NotificationMessage(login, "ACCOUNT_UPDATED", "Account details updated")
		);
		log.info("Account profile updated for login={}", login);
		return saved;
	}

	public List<OtherAccountResponse> getOtherAccounts(String login) {
		return accountRepository.findByLoginNot(login).stream()
				.map(OtherAccountResponse::from)
				.toList();
	}

	@Transactional
	public Account deposit(String login, BigDecimal amount) {
		log.info("Applying deposit for login={}, amount={}", login, amount);
		validateAmount(amount);
		Account account = getCurrentAccount(login);
		account.setBalance(account.getBalance().add(amount));
		return accountRepository.save(account);
	}

	@Transactional
	public Account withdraw(String login, BigDecimal amount) {
		log.info("Applying withdrawal for login={}, amount={}", login, amount);
		validateAmount(amount);
		Account account = getCurrentAccount(login);
		if (account.getBalance().compareTo(amount) < 0) {
			log.warn("Withdrawal rejected due to insufficient balance for login={}", login);
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance");
		}
		account.setBalance(account.getBalance().subtract(amount));
		return accountRepository.save(account);
	}

	@Transactional
	public Account transfer(String fromLogin, String toLogin, BigDecimal amount) {
		log.info("Applying transfer from login={} to login={}, amount={}", fromLogin, toLogin, amount);
		validateAmount(amount);
		if (fromLogin == null || fromLogin.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fromLogin must not be blank");
		}
		if (toLogin == null || toLogin.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "toLogin must not be blank");
		}
		if (fromLogin.equals(toLogin)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fromLogin and toLogin must be different");
		}

		Account fromAccount = getCurrentAccount(fromLogin);
		Account toAccount = getCurrentAccount(toLogin);

		if (fromAccount.getBalance().compareTo(amount) < 0) {
			log.warn("Transfer rejected due to insufficient balance for login={}", fromLogin);
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance");
		}

		fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
		toAccount.setBalance(toAccount.getBalance().add(amount));
		accountRepository.save(toAccount);
		return accountRepository.save(fromAccount);
	}

	private void validateAmount(BigDecimal amount) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be greater than 0");
		}
	}

	private void validateAccountData(String fullName, LocalDate birthDate) {
		if (fullName == null || fullName.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fullName must not be blank");
		}
		if (birthDate == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "birthDate must not be null");
		}
		if (Period.between(birthDate, LocalDate.now()).getYears() < 18) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Age must be 18 or older");
		}
	}

}
