package ru.yandex.practicum.mybankfront.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.mybankfront.service.MainPageService;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(MainController.class)
@AutoConfigureMockMvc(addFilters = false)
@TestPropertySource(properties = {
		"spring.cloud.config.enabled=false",
		"spring.config.import=optional:configserver:",
		"eureka.client.enabled=false"
})
class MainControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private MainPageService mainPageService;

	@Test
	void getAccountShouldLoadMainPage() throws Exception {
		mockMvc.perform(get("/account"))
				.andExpect(status().isOk())
				.andExpect(view().name("main"));

		verify(mainPageService).loadAccountPage(any());
	}

	@Test
	void postCashDepositShouldCallDeposit() throws Exception {
		mockMvc.perform(post("/cash")
						.param("value", "100.00")
						.param("action", "DEPOSIT"))
				.andExpect(status().isOk())
				.andExpect(view().name("main"));

		verify(mainPageService).deposit(any(), eq(new BigDecimal("100.00")));
	}

	@Test
	void postCashWithdrawShouldCallWithdraw() throws Exception {
		mockMvc.perform(post("/cash")
						.param("value", "50.00")
						.param("action", "WITHDRAW"))
				.andExpect(status().isOk())
				.andExpect(view().name("main"));

		verify(mainPageService).withdraw(any(), eq(new BigDecimal("50.00")));
	}

	@Test
	void postTransferShouldCallTransferWithBigDecimalAmount() throws Exception {
		mockMvc.perform(post("/transfer")
						.param("value", "50.00")
						.param("login", "petr"))
				.andExpect(status().isOk())
				.andExpect(view().name("main"));

		verify(mainPageService).transfer(any(), eq("petr"), eq(new BigDecimal("50.00")));
	}

}
