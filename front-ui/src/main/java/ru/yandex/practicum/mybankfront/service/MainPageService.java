package ru.yandex.practicum.mybankfront.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.client.RestClientResponseException;
import ru.yandex.practicum.mybankfront.controller.dto.AccountDto;
import ru.yandex.practicum.mybankfront.gateway.AccountsGatewayClient;
import ru.yandex.practicum.mybankfront.gateway.CashGatewayClient;
import ru.yandex.practicum.mybankfront.gateway.GatewayErrorMessageResolver;
import ru.yandex.practicum.mybankfront.gateway.TransferGatewayClient;
import ru.yandex.practicum.mybankfront.gateway.dto.AccountResponse;
import ru.yandex.practicum.mybankfront.gateway.dto.OtherAccountResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class MainPageService {
	private static final Logger log = LoggerFactory.getLogger(MainPageService.class);

	private final AccountsGatewayClient accountsGatewayClient;
	private final CashGatewayClient cashGatewayClient;
	private final TransferGatewayClient transferGatewayClient;
	private final GatewayErrorMessageResolver errorMessageResolver;

	public MainPageService(
			AccountsGatewayClient accountsGatewayClient,
			CashGatewayClient cashGatewayClient,
			TransferGatewayClient transferGatewayClient,
			GatewayErrorMessageResolver errorMessageResolver
	) {
		this.accountsGatewayClient = accountsGatewayClient;
		this.cashGatewayClient = cashGatewayClient;
		this.transferGatewayClient = transferGatewayClient;
		this.errorMessageResolver = errorMessageResolver;
	}

	public void loadAccountPage(Model model) {
		try {
			fillModel(model, accountsGatewayClient.getCurrentAccount(), accountsGatewayClient.getTransferTargets(), null, null);
		} catch (RestClientResponseException exception) {
			fillEmptyModel(model, List.of(errorMessageResolver.resolve(exception)), null);
		}
	}

	public void updateAccount(Model model, String fullName, LocalDate birthDate) {
		try {
			AccountResponse account = accountsGatewayClient.updateCurrentAccount(fullName, birthDate);
			fillModel(model, account, accountsGatewayClient.getTransferTargets(), "Данные аккаунта сохранены", null);
		} catch (RestClientResponseException exception) {
			fillModelWithFallback(model, fullName, birthDate, List.of(errorMessageResolver.resolve(exception)), null);
		}
	}

	public void deposit(Model model, BigDecimal amount) {
		log.info("Front UI deposit flow requested, amount={}", amount);
		processCashOperation(model, amount, true);
	}

	public void withdraw(Model model, BigDecimal amount) {
		log.info("Front UI withdrawal flow requested, amount={}", amount);
		processCashOperation(model, amount, false);
	}

	public void transfer(Model model, String toLogin, BigDecimal amount) {
		log.info("Front UI transfer flow requested to login={}, amount={}", toLogin, amount);
		try {
			AccountResponse account = transferGatewayClient.transfer(toLogin, amount);
			fillModel(
					model,
					account,
					accountsGatewayClient.getTransferTargets(),
					"Успешно переведено %s руб клиенту %s".formatted(amount.toPlainString(), toLogin),
					null
			);
		} catch (RestClientResponseException exception) {
			log.warn("Front UI transfer flow failed with downstream status={}", exception.getStatusCode());
			fillModelWithFallback(model, List.of(errorMessageResolver.resolve(exception)), null);
		}
	}

	private void processCashOperation(Model model, BigDecimal amount, boolean deposit) {
		try {
			AccountResponse account = deposit
					? cashGatewayClient.deposit(amount)
					: cashGatewayClient.withdraw(amount);
			String info = deposit
					? "Положено %s руб".formatted(amount.toPlainString())
					: "Снято %s руб".formatted(amount.toPlainString());
			fillModel(model, account, accountsGatewayClient.getTransferTargets(), info, null);
		} catch (RestClientResponseException exception) {
			log.warn("Front UI cash flow failed with downstream status={}", exception.getStatusCode());
			fillModelWithFallback(model, List.of(errorMessageResolver.resolve(exception)), null);
		}
	}

	private void fillModelWithFallback(
			Model model,
			String fullName,
			LocalDate birthDate,
			List<String> errors,
			String info
	) {
		try {
			fillModel(model, accountsGatewayClient.getCurrentAccount(), accountsGatewayClient.getTransferTargets(), info, errors);
			model.addAttribute("name", fullName);
			model.addAttribute("birthdate", birthDate.format(DateTimeFormatter.ISO_DATE));
		} catch (RestClientResponseException exception) {
			List<String> allErrors = new ArrayList<>(errors);
			allErrors.add(errorMessageResolver.resolve(exception));
			fillEmptyModel(model, allErrors, info);
			model.addAttribute("name", fullName);
			model.addAttribute("birthdate", birthDate.format(DateTimeFormatter.ISO_DATE));
		}
	}

	private void fillModelWithFallback(Model model, List<String> errors, String info) {
		try {
			fillModel(model, accountsGatewayClient.getCurrentAccount(), accountsGatewayClient.getTransferTargets(), info, errors);
		} catch (RestClientResponseException exception) {
			List<String> allErrors = new ArrayList<>(errors);
			allErrors.add(errorMessageResolver.resolve(exception));
			fillEmptyModel(model, allErrors, info);
		}
	}

	private void fillModel(
			Model model,
			AccountResponse account,
			List<OtherAccountResponse> transferTargets,
			String info,
			List<String> errors
	) {
		model.addAttribute("name", account.fullName());
		model.addAttribute("birthdate", account.birthDate().format(DateTimeFormatter.ISO_DATE));
		model.addAttribute("sum", formatBalance(account.balance()));
		model.addAttribute("accounts", mapAccounts(transferTargets));
		model.addAttribute("info", info);
		model.addAttribute("errors", errors);
	}

	private void fillEmptyModel(Model model, List<String> errors, String info) {
		model.addAttribute("name", "");
		model.addAttribute("birthdate", "");
		model.addAttribute("sum", "0.00");
		model.addAttribute("accounts", List.<AccountDto>of());
		model.addAttribute("info", info);
		model.addAttribute("errors", errors);
	}

	private List<AccountDto> mapAccounts(List<OtherAccountResponse> transferTargets) {
		return transferTargets.stream()
				.map(account -> new AccountDto(account.login(), account.fullName()))
				.toList();
	}

	private String formatBalance(BigDecimal balance) {
		return balance.setScale(2, RoundingMode.HALF_UP).toPlainString();
	}

}
