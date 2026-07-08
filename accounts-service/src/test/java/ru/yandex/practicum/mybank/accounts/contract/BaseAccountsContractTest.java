package ru.yandex.practicum.mybank.accounts.contract;

import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.mybank.accounts.entity.Account;
import ru.yandex.practicum.mybank.accounts.service.AccountService;
import ru.yandex.practicum.mybank.accounts.service.OutboxProcessingService;
import ru.yandex.practicum.mybank.accounts.service.OutboxService;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@SpringBootTest(properties = {
		"spring.config.location=classpath:/application-contract-test.yml",
		"spring.cloud.config.enabled=false",
		"eureka.client.enabled=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("contract-test")
public abstract class BaseAccountsContractTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private AccountService accountService;

	@MockBean
	private OutboxProcessingService outboxProcessingService;

	@MockBean
	private OutboxService outboxService;

	@BeforeEach
	void setUpContractTest() {
		RestAssuredMockMvc.mockMvc(mockMvc);

		Account depositAccount = account("user1", "User One", "200.00");
		Account withdrawAccount = account("user1", "User One", "150.00");
		Account transferAccount = account("user1", "User One", "50.00");

		when(accountService.deposit(eq("user1"), eq(new BigDecimal("100.00")))).thenReturn(depositAccount);
		when(accountService.withdraw(eq("user1"), eq(new BigDecimal("50.00")))).thenReturn(withdrawAccount);
		when(accountService.transfer(eq("user1"), eq("user2"), eq(new BigDecimal("50.00"))))
				.thenReturn(transferAccount);
		when(accountService.withdraw(eq("user1"), eq(new BigDecimal("1000.00"))))
				.thenThrow(new ResponseStatusException(BAD_REQUEST, "Insufficient balance"));
		when(accountService.deposit(eq("missing"), eq(new BigDecimal("100.00"))))
				.thenThrow(new ResponseStatusException(NOT_FOUND, "Account not found"));
	}

	private static Account account(String login, String fullName, String balance) {
		Account account = new Account(login, fullName, LocalDate.of(1990, 1, 1), new BigDecimal(balance));
		account.setId(1L);
		account.setVersion(0L);
		return account;
	}

}
