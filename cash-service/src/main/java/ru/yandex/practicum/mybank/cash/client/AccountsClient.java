package ru.yandex.practicum.mybank.cash.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.yandex.practicum.mybank.cash.dto.AccountResponse;
import ru.yandex.practicum.mybank.cash.dto.MoneyOperationRequest;

@FeignClient(name = "accounts-service", url = "${app.clients.accounts-service.url:#{null}}")
public interface AccountsClient {

	@PostMapping("/internal/accounts/{login}/deposit")
	AccountResponse deposit(@PathVariable("login") String login, @RequestBody MoneyOperationRequest request);

	@PostMapping("/internal/accounts/{login}/withdraw")
	AccountResponse withdraw(@PathVariable("login") String login, @RequestBody MoneyOperationRequest request);

}
