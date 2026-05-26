package ru.yandex.practicum.mybank.accounts.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.mybank.accounts.dto.OtherAccountResponse;
import ru.yandex.practicum.mybank.accounts.entity.Account;
import ru.yandex.practicum.mybank.accounts.repository.AccountRepository;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
public class AccountService {

	private final AccountRepository accountRepository;

	public AccountService(AccountRepository accountRepository) {
		this.accountRepository = accountRepository;
	}

	public Account getCurrentAccount(String login) {
		return accountRepository.findByLogin(login)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
	}

	public Account updateCurrentAccount(String login, String fullName, LocalDate birthDate) {
		validateAccountData(fullName, birthDate);
		Account account = getCurrentAccount(login);
		account.setFullName(fullName);
		account.setBirthDate(birthDate);
		return accountRepository.save(account);
	}

	public List<OtherAccountResponse> getOtherAccounts(String login) {
		return accountRepository.findByLoginNot(login).stream()
				.map(OtherAccountResponse::from)
				.toList();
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
