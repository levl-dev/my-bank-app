package ru.yandex.practicum.mybank.transfer.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.yandex.practicum.mybank.transfer.dto.AccountResponse;
import ru.yandex.practicum.mybank.transfer.dto.AccountsTransferRequest;

@FeignClient(name = "accounts-service")
public interface AccountsClient {

	@PostMapping("/internal/accounts/transfer")
	AccountResponse transfer(@RequestBody AccountsTransferRequest request);

}
