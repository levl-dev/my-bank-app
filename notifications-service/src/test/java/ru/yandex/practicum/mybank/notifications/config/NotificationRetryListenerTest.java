package ru.yandex.practicum.mybank.notifications.config;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;
import ru.yandex.practicum.mybank.notifications.metrics.NotificationMetrics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NotificationRetryListenerTest {

	@Test
	void retriesShouldNotIncrementButRecoveryShouldIncrementOnce() {
		SimpleMeterRegistry registry = new SimpleMeterRegistry();
		NotificationRetryListener listener = new NotificationRetryListener(new NotificationMetrics(registry));
		ConsumerRecord<String, NotificationMessage> record = record(
				new NotificationMessage("ivan", "TEST", "message"));
		RuntimeException failure = new RuntimeException("processing failed");

		listener.failedDelivery(record, failure, 1);
		listener.failedDelivery(record, failure, 2);
		listener.failedDelivery(record, failure, 3);

		assertThrows(io.micrometer.core.instrument.search.MeterNotFoundException.class,
				() -> registry.get("bank.notification.failed").counter());

		listener.recovered(record, failure);

		assertEquals(1.0, registry.get("bank.notification.failed")
				.tag("login", "ivan").counter().count());
	}

	@Test
	void recoveryWithUnexpectedValueShouldUseUnknownLogin() {
		SimpleMeterRegistry registry = new SimpleMeterRegistry();
		NotificationRetryListener listener = new NotificationRetryListener(new NotificationMetrics(registry));

		listener.recovered(new ConsumerRecord<>("topic", 0, 1L, "key", "malformed"),
				new RuntimeException("processing failed"));

		assertEquals(1.0, registry.get("bank.notification.failed")
				.tag("login", "unknown").counter().count());
	}

	private ConsumerRecord<String, NotificationMessage> record(NotificationMessage message) {
		return new ConsumerRecord<>("topic", 0, 1L, "key", message);
	}
}
