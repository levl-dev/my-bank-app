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
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AccountController.class)
@Import({SecurityConfig.class, ControllerTestJwtConfig.class})
class AccountControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private AccountService accountService;

	@Test
	void getCurrentAccountShouldReturnAccountFromService() throws Exception {
		Account account = new Account("ivan", "Ivan Ivanov", LocalDate.of(1990, 1, 1), new BigDecimal("1000.00"));
		account.setId(1L);
		account.setVersion(0L);
		when(accountService.getCurrentAccount("ivan")).thenReturn(account);

		mockMvc.perform(get("/me")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.login").value("ivan"))
				.andExpect(jsonPath("$.balance").value(1000.00));

		verify(accountService).getCurrentAccount("ivan");
	}

	@Test
	void updateCurrentAccountShouldCallService() throws Exception {
		Account account = new Account("ivan", "New Name", LocalDate.of(1991, 2, 2), new BigDecimal("1000.00"));
		account.setId(1L);
		account.setVersion(1L);
		when(accountService.updateCurrentAccount(eq("ivan"), eq("New Name"), eq(LocalDate.of(1991, 2, 2))))
				.thenReturn(account);

		mockMvc.perform(put("/me")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"fullName":"New Name","birthDate":"1991-02-02"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.fullName").value("New Name"));

		verify(accountService).updateCurrentAccount("ivan", "New Name", LocalDate.of(1991, 2, 2));
	}

	@Test
	void updateCurrentAccountShouldReturnBadRequestWhenValidationFails() throws Exception {
		mockMvc.perform(put("/me")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"fullName":"","birthDate":"1991-02-02"}
								"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void getTransferTargetsShouldReturnTargetsFromService() throws Exception {
		when(accountService.getOtherAccounts("ivan")).thenReturn(List.of());

		mockMvc.perform(get("/transfer-targets")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN))
				.andExpect(status().isOk());

		verify(accountService).getOtherAccounts("ivan");
	}

}
