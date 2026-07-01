package ru.yandex.practicum.mybank.cash.contract;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cloud.contract.stubrunner.spring.AutoConfigureStubRunner;
import org.springframework.cloud.contract.stubrunner.spring.StubRunnerProperties;
import org.springframework.test.context.ActiveProfiles;
import ru.yandex.practicum.mybank.cash.client.AccountsClient;
import ru.yandex.practicum.mybank.cash.dto.AccountResponse;
import ru.yandex.practicum.mybank.cash.dto.MoneyOperationRequest;
import ru.yandex.practicum.mybank.cash.repository.CashOperationRepository;
import ru.yandex.practicum.mybank.cash.repository.OutboxEventRepository;
import ru.yandex.practicum.mybank.cash.service.OperationRecoveryService;
import ru.yandex.practicum.mybank.cash.service.OutboxProcessingService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(
		webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
		properties = {
				"spring.config.location=classpath:/application-contract-test.yml",
				"spring.cloud.config.enabled=false",
				"eureka.client.enabled=false",
				"spring.task.scheduling.enabled=false"
		}
)
@ActiveProfiles("contract-test")
@AutoConfigureStubRunner(
		stubsMode = StubRunnerProperties.StubsMode.CLASSPATH,
		ids = "ru.yandex.practicum.mybank:accounts-service:+:stubs:8091"
)
class AccountsClientContractTest {

	@MockBean
	private CashOperationRepository cashOperationRepository;

	@MockBean
	private OutboxEventRepository outboxEventRepository;

	@MockBean
	private OutboxProcessingService outboxProcessingService;

	@MockBean
	private OperationRecoveryService operationRecoveryService;

	@Autowired
	private AccountsClient accountsClient;

	@Test
	void depositShouldMatchContract() {
		AccountResponse response = accountsClient.deposit(
				"user1",
				new MoneyOperationRequest(new BigDecimal("100.00"))
		);

		assertEquals("user1", response.login());
		assertEquals("User One", response.fullName());
		assertEquals(new BigDecimal("200.00"), response.balance());
	}

	@Test
	void withdrawShouldMatchContract() {
		AccountResponse response = accountsClient.withdraw(
				"user1",
				new MoneyOperationRequest(new BigDecimal("50.00"))
		);

		assertEquals("user1", response.login());
		assertEquals("User One", response.fullName());
		assertEquals(new BigDecimal("150.00"), response.balance());
	}

}
