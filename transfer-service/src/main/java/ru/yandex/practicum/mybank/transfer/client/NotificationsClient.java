package ru.yandex.practicum.mybank.transfer.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.yandex.practicum.mybank.transfer.dto.CreateNotificationRequest;

@FeignClient(name = "notifications-service")
public interface NotificationsClient {

	@PostMapping("/internal/notifications")
	void createNotification(@RequestBody CreateNotificationRequest request);

}
