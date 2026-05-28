package ru.yandex.practicum.mybank.notifications.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.mybank.notifications.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.notifications.dto.NotificationResponse;
import ru.yandex.practicum.mybank.notifications.service.NotificationService;

@RestController
@RequestMapping("/internal/notifications")
public class NotificationController {

	private final NotificationService notificationService;

	public NotificationController(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@PostMapping
	public NotificationResponse createNotification(@Valid @RequestBody CreateNotificationRequest request) {
		return notificationService.createNotification(request);
	}

}
