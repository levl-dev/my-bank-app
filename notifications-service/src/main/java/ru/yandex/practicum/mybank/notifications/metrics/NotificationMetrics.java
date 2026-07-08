package ru.yandex.practicum.mybank.notifications.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class NotificationMetrics {

	private static final String FAILED_NOTIFICATION = "bank.notification.failed";
	private static final String UNKNOWN_LOGIN = "unknown";

	private final MeterRegistry meterRegistry;

	public NotificationMetrics(MeterRegistry meterRegistry) {
		this.meterRegistry = meterRegistry;
	}

	public void recordFailedNotification(String login) {
		String metricLogin = login == null || login.isBlank() ? UNKNOWN_LOGIN : login;
		meterRegistry.counter(FAILED_NOTIFICATION, "login", metricLogin).increment();
	}
}
