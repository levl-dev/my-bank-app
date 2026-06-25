package ru.yandex.practicum.mybank.cash.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.yandex.practicum.mybank.cash.dto.CreateNotificationRequest;

@FeignClient(name = "notifications-service", url = "${app.clients.notifications-service.url:#{null}}")
public interface NotificationsClient {

	@PostMapping("/internal/notifications")
	void createNotification(@RequestBody CreateNotificationRequest request);

}
