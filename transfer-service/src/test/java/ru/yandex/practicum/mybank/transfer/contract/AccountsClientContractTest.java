package ru.yandex.practicum.mybank.transfer.contract;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cloud.contract.stubrunner.spring.AutoConfigureStubRunner;
import org.springframework.cloud.contract.stubrunner.spring.StubRunnerProperties;
import org.springframework.test.context.ActiveProfiles;
import ru.yandex.practicum.mybank.transfer.client.AccountsClient;
import ru.yandex.practicum.mybank.transfer.dto.AccountResponse;
import ru.yandex.practicum.mybank.transfer.dto.AccountsTransferRequest;
import ru.yandex.practicum.mybank.transfer.repository.OutboxEventRepository;
import ru.yandex.practicum.mybank.transfer.repository.TransferOperationRepository;
import ru.yandex.practicum.mybank.transfer.service.OperationRecoveryService;
import ru.yandex.practicum.mybank.transfer.service.OutboxProcessingService;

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
	private TransferOperationRepository transferOperationRepository;

	@MockBean
	private OutboxEventRepository outboxEventRepository;

	@MockBean
	private OutboxProcessingService outboxProcessingService;

	@MockBean
	private OperationRecoveryService operationRecoveryService;

	@Autowired
	private AccountsClient accountsClient;

	@Test
	void transferShouldMatchContract() {
		AccountResponse response = accountsClient.transfer(
				new AccountsTransferRequest("user1", "user2", new BigDecimal("50.00"))
		);

		assertEquals("user1", response.login());
		assertEquals("User One", response.fullName());
		assertEquals(new BigDecimal("50.00"), response.balance());
	}

}
