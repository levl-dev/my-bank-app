package ru.yandex.practicum.mybank.cash.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.mybank.cash.config.SecurityConfig;
import ru.yandex.practicum.mybank.cash.dto.AccountResponse;
import ru.yandex.practicum.mybank.cash.service.CashService;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CashController.class)
@Import({SecurityConfig.class, ControllerTestJwtConfig.class})
class CashControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private CashService cashService;

	@MockBean
	private ClientRegistrationRepository clientRegistrationRepository;

	@MockBean
	private OAuth2AuthorizedClientService oAuth2AuthorizedClientService;

	@Test
	void depositShouldCallCashService() throws Exception {
		AccountResponse response = accountResponse(new BigDecimal("1100.00"));
		when(cashService.deposit(eq("ivan"), eq(new BigDecimal("100.00")))).thenReturn(response);

		mockMvc.perform(post("/deposit")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"amount\":100.00}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.balance").value(1100.00));

		verify(cashService).deposit("ivan", new BigDecimal("100.00"));
	}

	@Test
	void withdrawShouldCallCashService() throws Exception {
		AccountResponse response = accountResponse(new BigDecimal("900.00"));
		when(cashService.withdraw(eq("ivan"), eq(new BigDecimal("50.00")))).thenReturn(response);

		mockMvc.perform(post("/withdraw")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"amount\":50.00}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.balance").value(900.00));

		verify(cashService).withdraw("ivan", new BigDecimal("50.00"));
	}

	@Test
	void depositShouldReturnBadRequestWhenAmountInvalid() throws Exception {
		mockMvc.perform(post("/deposit")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"amount\":0}"))
				.andExpect(status().isBadRequest());
	}

	private static AccountResponse accountResponse(BigDecimal balance) {
		return new AccountResponse(1L, "ivan", "Ivan Ivanov", LocalDate.of(1990, 1, 1), balance, 0L);
	}

}
