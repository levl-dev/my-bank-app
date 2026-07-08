package ru.yandex.practicum.mybank.accounts.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.mybank.accounts.entity.Account;
import ru.yandex.practicum.mybank.accounts.repository.AccountRepository;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

	private static final String LOGIN = "user1";
	private static final String LOGIN2 = "user2";
	private static final String FULL_NAME = "User One";
	private static final String FULL_NAME2 = "User Two";
	private static final LocalDate BIRTH_DATE = LocalDate.of(1990, 1, 1);
	private static final LocalDate BIRTH_DATE2 = LocalDate.of(1991, 1, 1);
	private static final BigDecimal AMOUNT_100 = new BigDecimal("100.00");
	private static final BigDecimal AMOUNT_50 = new BigDecimal("50.00");
	private static final BigDecimal AMOUNT_25 = new BigDecimal("25.00");

	@Mock
	private AccountRepository accountRepository;

	@Mock
	private OutboxService outboxService;

	@InjectMocks
	private AccountService accountService;

	@Test
	void getCurrentAccountShouldReturnAccount() {
		Account account = account(LOGIN, FULL_NAME, BIRTH_DATE, AMOUNT_100);
		when(accountRepository.findByLogin(LOGIN)).thenReturn(Optional.of(account));

		Account result = accountService.getCurrentAccount(LOGIN);

		assertSame(account, result);
	}

	@Test
	void getCurrentAccountShouldFailWhenAccountNotFound() {
		when(accountRepository.findByLogin(LOGIN)).thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> accountService.getCurrentAccount(LOGIN)
		);

		assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
	}

	@Test
	void updateCurrentAccountShouldUpdateFullNameAndBirthDate() {
		Account account = account(LOGIN, FULL_NAME, BIRTH_DATE, AMOUNT_100);
		LocalDate newBirthDate = LocalDate.of(1992, 1, 1);
		when(accountRepository.findByLogin(LOGIN)).thenReturn(Optional.of(account));
		when(accountRepository.save(account)).thenReturn(account);

		Account result = accountService.updateCurrentAccount(LOGIN, FULL_NAME2, newBirthDate);

		assertEquals(FULL_NAME2, result.getFullName());
		assertEquals(newBirthDate, result.getBirthDate());
		verify(accountRepository).save(account);
		verify(outboxService).saveNotificationEvent(
				"ACCOUNT_UPDATED",
				new NotificationMessage(LOGIN, "ACCOUNT_UPDATED", "Account details updated")
		);
	}

	@Test
	void updateCurrentAccountShouldFailWhenFullNameIsBlank() {
		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> accountService.updateCurrentAccount(LOGIN, " ", BIRTH_DATE)
		);

		assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
	}

	@Test
	void updateCurrentAccountShouldFailWhenAgeIsLessThan18() {
		LocalDate underageBirthDate = LocalDate.now().minusYears(17);

		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> accountService.updateCurrentAccount(LOGIN, FULL_NAME, underageBirthDate)
		);

		assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
	}

	@Test
	void depositShouldIncreaseBalance() {
		Account account = account(LOGIN, FULL_NAME, BIRTH_DATE, AMOUNT_100);
		when(accountRepository.findByLogin(LOGIN)).thenReturn(Optional.of(account));
		when(accountRepository.save(account)).thenReturn(account);

		Account result = accountService.deposit(LOGIN, AMOUNT_50);

		assertEquals(new BigDecimal("150.00"), result.getBalance());
		verify(accountRepository).save(account);
	}

	@Test
	void withdrawShouldDecreaseBalance() {
		Account account = account(LOGIN, FULL_NAME, BIRTH_DATE, AMOUNT_100);
		when(accountRepository.findByLogin(LOGIN)).thenReturn(Optional.of(account));
		when(accountRepository.save(account)).thenReturn(account);

		Account result = accountService.withdraw(LOGIN, AMOUNT_50);

		assertEquals(AMOUNT_50, result.getBalance());
		verify(accountRepository).save(account);
	}

	@Test
	void withdrawShouldFailWhenBalanceIsNotEnough() {
		Account account = account(LOGIN, FULL_NAME, BIRTH_DATE, AMOUNT_25);
		when(accountRepository.findByLogin(LOGIN)).thenReturn(Optional.of(account));

		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> accountService.withdraw(LOGIN, AMOUNT_100)
		);

		assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
	}

	@Test
	void transferShouldMoveMoneyBetweenAccounts() {
		Account fromAccount = account(LOGIN, FULL_NAME, BIRTH_DATE, AMOUNT_100);
		Account toAccount = account(LOGIN2, FULL_NAME2, BIRTH_DATE2, BigDecimal.ZERO);
		when(accountRepository.findByLogin(LOGIN)).thenReturn(Optional.of(fromAccount));
		when(accountRepository.findByLogin(LOGIN2)).thenReturn(Optional.of(toAccount));
		when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Account result = accountService.transfer(LOGIN, LOGIN2, AMOUNT_50);

		assertEquals(AMOUNT_50, fromAccount.getBalance());
		assertEquals(AMOUNT_50, toAccount.getBalance());
		assertSame(fromAccount, result);
		verify(accountRepository).save(toAccount);
		verify(accountRepository).save(fromAccount);
	}

	@Test
	void transferShouldFailWhenFromLoginEqualsToLogin() {
		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> accountService.transfer(LOGIN, LOGIN, AMOUNT_50)
		);

		assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
	}

	@Test
	void transferShouldFailWhenAmountIsZeroOrNegative() {
		ResponseStatusException zeroException = assertThrows(
				ResponseStatusException.class,
				() -> accountService.transfer(LOGIN, LOGIN2, BigDecimal.ZERO)
		);
		ResponseStatusException negativeException = assertThrows(
				ResponseStatusException.class,
				() -> accountService.transfer(LOGIN, LOGIN2, new BigDecimal("-1.00"))
		);

		assertEquals(HttpStatus.BAD_REQUEST, zeroException.getStatusCode());
		assertEquals(HttpStatus.BAD_REQUEST, negativeException.getStatusCode());
	}

	private Account account(String login, String fullName, LocalDate birthDate, BigDecimal balance) {
		return new Account(login, fullName, birthDate, balance);
	}

}
