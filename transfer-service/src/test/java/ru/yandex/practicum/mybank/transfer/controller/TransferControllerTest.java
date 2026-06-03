package ru.yandex.practicum.mybank.transfer.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.mybank.transfer.config.SecurityConfig;
import ru.yandex.practicum.mybank.transfer.dto.AccountResponse;
import ru.yandex.practicum.mybank.transfer.service.TransferService;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TransferController.class)
@Import({SecurityConfig.class, ControllerTestJwtConfig.class})
class TransferControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private TransferService transferService;

	@MockBean
	private ClientRegistrationRepository clientRegistrationRepository;

	@MockBean
	private OAuth2AuthorizedClientService oAuth2AuthorizedClientService;

	@Test
	void transferShouldCallTransferService() throws Exception {
		AccountResponse response = new AccountResponse(
				1L, "ivan", "Ivan Ivanov", LocalDate.of(1990, 1, 1), new BigDecimal("950.00"), 0L
		);
		when(transferService.transfer(eq("ivan"), eq("petr"), eq(new BigDecimal("50.00")))).thenReturn(response);

		mockMvc.perform(post("/transfer")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"toLogin\":\"petr\",\"amount\":50.00}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.balance").value(950.00));

		verify(transferService).transfer("ivan", "petr", new BigDecimal("50.00"));
	}

	@Test
	void transferShouldReturnBadRequestWhenAmountInvalid() throws Exception {
		mockMvc.perform(post("/transfer")
						.header("Authorization", "Bearer " + ControllerTestJwtConfig.TEST_TOKEN)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"toLogin\":\"petr\",\"amount\":-10}"))
				.andExpect(status().isBadRequest());
	}

}
