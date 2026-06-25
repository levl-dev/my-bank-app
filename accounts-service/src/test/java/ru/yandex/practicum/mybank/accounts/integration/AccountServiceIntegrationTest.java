package ru.yandex.practicum.mybank.accounts.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.yandex.practicum.mybank.accounts.entity.Account;
import ru.yandex.practicum.mybank.accounts.repository.AccountRepository;
import ru.yandex.practicum.mybank.accounts.service.AccountService;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
		"spring.config.location=classpath:/application-integration-test.yml"
})
@ActiveProfiles("integration-test")
@Testcontainers
class AccountServiceIntegrationTest {

	private static final String LOGIN1 = "user1";
	private static final String LOGIN2 = "user2";
	private static final String FULL_NAME1 = "User One";
	private static final String FULL_NAME2 = "User Two";
	private static final LocalDate BIRTH_DATE1 = LocalDate.of(1990, 1, 1);
	private static final LocalDate BIRTH_DATE2 = LocalDate.of(1991, 1, 1);
	private static final BigDecimal BALANCE1 = new BigDecimal("100.00");
	private static final BigDecimal BALANCE2 = new BigDecimal("50.00");
	private static final BigDecimal AMOUNT_50 = new BigDecimal("50.00");
	private static final BigDecimal AMOUNT_25 = new BigDecimal("25.00");

	@Container
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

	@DynamicPropertySource
	static void configureProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.url", postgres::getJdbcUrl);
		registry.add("spring.datasource.username", postgres::getUsername);
		registry.add("spring.datasource.password", postgres::getPassword);
		registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
		registry.add("spring.cloud.config.enabled", () -> "false");
		registry.add("eureka.client.enabled", () -> "false");
	}

	@Autowired
	private AccountRepository accountRepository;

	@Autowired
	private AccountService accountService;

	@BeforeEach
	void setUp() {
		accountRepository.deleteAll();
		accountRepository.save(new Account(LOGIN1, FULL_NAME1, BIRTH_DATE1, BALANCE1));
		accountRepository.save(new Account(LOGIN2, FULL_NAME2, BIRTH_DATE2, BALANCE2));
	}

	@Test
	void depositShouldPersistBalanceChange() {
		accountService.deposit(LOGIN1, AMOUNT_50);

		Account account = accountRepository.findByLogin(LOGIN1).orElseThrow();
		assertEquals(new BigDecimal("150.00"), account.getBalance());
	}

	@Test
	void withdrawShouldPersistBalanceChange() {
		accountService.withdraw(LOGIN1, AMOUNT_25);

		Account account = accountRepository.findByLogin(LOGIN1).orElseThrow();
		assertEquals(new BigDecimal("75.00"), account.getBalance());
	}

	@Test
	void transferShouldPersistBalanceChangesForBothAccounts() {
		accountService.transfer(LOGIN1, LOGIN2, AMOUNT_50);

		Account fromAccount = accountRepository.findByLogin(LOGIN1).orElseThrow();
		Account toAccount = accountRepository.findByLogin(LOGIN2).orElseThrow();
		assertEquals(new BigDecimal("50.00"), fromAccount.getBalance());
		assertEquals(new BigDecimal("100.00"), toAccount.getBalance());
	}

}
