package ru.yandex.practicum.mybankfront.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.yandex.practicum.mybankfront.controller.dto.CashAction;
import ru.yandex.practicum.mybankfront.service.MainPageService;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
public class MainController {

	private final MainPageService mainPageService;

	public MainController(MainPageService mainPageService) {
		this.mainPageService = mainPageService;
	}

	@GetMapping
	public String index() {
		return "redirect:/account";
	}

	@GetMapping("/account")
	public String getAccount(Model model) {
		mainPageService.loadAccountPage(model);
		return "main";
	}

	@PostMapping("/account")
	public String editAccount(
			Model model,
			@RequestParam("name") String name,
			@RequestParam("birthdate") LocalDate birthdate
	) {
		mainPageService.updateAccount(model, name, birthdate);
		return "main";
	}

	@PostMapping("/cash")
	public String editCash(
			Model model,
			@RequestParam("value") int value,
			@RequestParam("action") CashAction action
	) {
		BigDecimal amount = BigDecimal.valueOf(value);
		if (action == CashAction.PUT) {
			mainPageService.deposit(model, amount);
		} else {
			mainPageService.withdraw(model, amount);
		}
		return "main";
	}

	@PostMapping("/transfer")
	public String transfer(
			Model model,
			@RequestParam("value") int value,
			@RequestParam("login") String login
	) {
		mainPageService.transfer(model, login, BigDecimal.valueOf(value));
		return "main";
	}

}
