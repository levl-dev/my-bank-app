package ru.yandex.practicum.mybank.accounts.contract;

import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.mybank.accounts.entity.Account;
import ru.yandex.practicum.mybank.accounts.service.AccountService;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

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

	@BeforeEach
	void setUpContractTest() {
		RestAssuredMockMvc.mockMvc(mockMvc);

		Account account = new Account("user1", "User One", LocalDate.of(1990, 1, 1), new BigDecimal("200.00"));
		account.setId(1L);
		account.setVersion(0L);

		when(accountService.deposit(eq("user1"), eq(new BigDecimal("100.00")))).thenReturn(account);
	}

}
