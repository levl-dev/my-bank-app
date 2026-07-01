package ru.yandex.practicum.mybank.accounts.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.mybank.accounts.config.SecurityConfig;
import ru.yandex.practicum.mybank.accounts.entity.Account;
import ru.yandex.practicum.mybank.accounts.service.AccountService;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = InternalAccountController.class)
@Import({SecurityConfig.class, ControllerTestJwtConfig.class})
class InternalAccountControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private AccountService accountService;

	@Test
	void depositShouldCallService() throws Exception {
		Account account = account("user1", "150.00");
		when(accountService.deposit(eq("user1"), eq(new BigDecimal("100.00")))).thenReturn(account);

		mockMvc.perform(post("/internal/accounts/user1/deposit")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"amount\":100.00}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.balance").value(150.00));

		verify(accountService).deposit("user1", new BigDecimal("100.00"));
	}

	@Test
	void withdrawShouldCallService() throws Exception {
		Account account = account("user1", "150.00");
		when(accountService.withdraw(eq("user1"), eq(new BigDecimal("50.00")))).thenReturn(account);

		mockMvc.perform(post("/internal/accounts/user1/withdraw")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"amount\":50.00}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.balance").value(150.00));

		verify(accountService).withdraw("user1", new BigDecimal("50.00"));
	}

	@Test
	void transferShouldCallService() throws Exception {
		Account account = account("user1", "50.00");
		when(accountService.transfer(eq("user1"), eq("user2"), eq(new BigDecimal("50.00")))).thenReturn(account);

		mockMvc.perform(post("/internal/accounts/transfer")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"fromLogin":"user1","toLogin":"user2","amount":50.00}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.balance").value(50.00));

		verify(accountService).transfer("user1", "user2", new BigDecimal("50.00"));
	}

	@Test
	void depositShouldReturnBadRequestWhenAmountInvalid() throws Exception {
		mockMvc.perform(post("/internal/accounts/user1/deposit")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"amount\":-1}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void internalEndpointShouldReturnUnauthorizedWithoutToken() throws Exception {
		mockMvc.perform(post("/internal/accounts/user1/deposit")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"amount\":100.00}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void internalEndpointShouldReturnForbiddenWithoutRequiredRole() throws Exception {
		mockMvc.perform(post("/internal/accounts/user1/deposit")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TOKEN_WITHOUT_REQUIRED_ROLE)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"amount\":100.00}"))
				.andExpect(status().isForbidden());
	}

	private static Account account(String login, String balance) {
		Account account = new Account(login, "User One", LocalDate.of(1990, 1, 1), new BigDecimal(balance));
		account.setId(1L);
		account.setVersion(0L);
		return account;
	}

}
