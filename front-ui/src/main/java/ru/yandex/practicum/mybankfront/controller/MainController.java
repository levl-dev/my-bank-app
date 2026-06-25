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
			@RequestParam("value") BigDecimal value,
			@RequestParam("action") CashAction action
	) {
		if (action == CashAction.DEPOSIT) {
			mainPageService.deposit(model, value);
		} else {
			mainPageService.withdraw(model, value);
		}
		return "main";
	}

	@PostMapping("/transfer")
	public String transfer(
			Model model,
			@RequestParam("value") BigDecimal value,
			@RequestParam("login") String login
	) {
		mainPageService.transfer(model, login, value);
		return "main";
	}

}
