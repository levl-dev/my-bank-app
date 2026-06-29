package ru.yandex.practicum.mybankfront.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import ru.yandex.practicum.mybankfront.gateway.AccountsGatewayClient;
import ru.yandex.practicum.mybankfront.gateway.CashGatewayClient;
import ru.yandex.practicum.mybankfront.gateway.GatewayErrorMessageResolver;
import ru.yandex.practicum.mybankfront.gateway.TransferGatewayClient;
import ru.yandex.practicum.mybankfront.gateway.dto.AccountResponse;
import ru.yandex.practicum.mybankfront.gateway.dto.OtherAccountResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MainPageServiceTest {

	private static final BigDecimal AMOUNT_100 = new BigDecimal("100.00");
	private static final BigDecimal AMOUNT_50 = new BigDecimal("50.00");

	@Mock
	private AccountsGatewayClient accountsGatewayClient;

	@Mock
	private CashGatewayClient cashGatewayClient;

	@Mock
	private TransferGatewayClient transferGatewayClient;

	@Mock
	private GatewayErrorMessageResolver errorMessageResolver;

	@InjectMocks
	private MainPageService mainPageService;

	@Test
	void loadAccountPageShouldPopulateModelFromGateway() {
		Model model = new ConcurrentModel();
		AccountResponse account = account("ivan", "Ivan Ivanov", AMOUNT_100);
		when(accountsGatewayClient.getCurrentAccount()).thenReturn(account);
		when(accountsGatewayClient.getTransferTargets()).thenReturn(List.of(otherAccount("petr", "Petr Petrov")));

		mainPageService.loadAccountPage(model);

		assertEquals("Ivan Ivanov", model.getAttribute("name"));
		assertEquals("100.00", model.getAttribute("sum"));
		verify(accountsGatewayClient).getCurrentAccount();
		verify(accountsGatewayClient).getTransferTargets();
	}

	@Test
	void depositShouldCallCashGatewayClient() {
		Model model = new ConcurrentModel();
		AccountResponse account = account("ivan", "Ivan Ivanov", new BigDecimal("1100.00"));
		when(cashGatewayClient.deposit(AMOUNT_100)).thenReturn(account);
		when(accountsGatewayClient.getTransferTargets()).thenReturn(List.of());

		mainPageService.deposit(model, AMOUNT_100);

		verify(cashGatewayClient).deposit(AMOUNT_100);
	}

	@Test
	void withdrawShouldCallCashGatewayClient() {
		Model model = new ConcurrentModel();
		AccountResponse account = account("ivan", "Ivan Ivanov", new BigDecimal("900.00"));
		when(cashGatewayClient.withdraw(AMOUNT_50)).thenReturn(account);
		when(accountsGatewayClient.getTransferTargets()).thenReturn(List.of());

		mainPageService.withdraw(model, AMOUNT_50);

		verify(cashGatewayClient).withdraw(AMOUNT_50);
	}

	@Test
	void transferShouldCallTransferGatewayClientWithBigDecimalAmount() {
		Model model = new ConcurrentModel();
		AccountResponse account = account("ivan", "Ivan Ivanov", new BigDecimal("950.00"));
		when(transferGatewayClient.transfer("petr", AMOUNT_50)).thenReturn(account);
		when(accountsGatewayClient.getTransferTargets()).thenReturn(List.of());

		mainPageService.transfer(model, "petr", AMOUNT_50);

		verify(transferGatewayClient).transfer("petr", AMOUNT_50);
	}

	private static AccountResponse account(String login, String fullName, BigDecimal balance) {
		return new AccountResponse(1L, login, fullName, LocalDate.of(1990, 1, 1), balance, 0L);
	}

	private static OtherAccountResponse otherAccount(String login, String fullName) {
		return new OtherAccountResponse(login, fullName);
	}

}
