package ru.yandex.practicum.mybank.notifications.config;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.listener.RetryListener;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;
import ru.yandex.practicum.mybank.notifications.metrics.NotificationMetrics;

@Component
public class NotificationRetryListener implements RetryListener {
	private static final Logger log = LoggerFactory.getLogger(NotificationRetryListener.class);

	private final NotificationMetrics notificationMetrics;

	public NotificationRetryListener(NotificationMetrics notificationMetrics) {
		this.notificationMetrics = notificationMetrics;
	}

	@Override
	public void failedDelivery(ConsumerRecord<?, ?> record, Exception exception, int deliveryAttempt) {
		log.warn("Notification processing failed: topic={}, partition={}, offset={}, attempt={}",
				record.topic(), record.partition(), record.offset(), deliveryAttempt, exception);
	}

	@Override
	public void recovered(ConsumerRecord<?, ?> record, Exception exception) {
		String login = record.value() instanceof NotificationMessage message
				? message.recipientLogin()
				: null;
		notificationMetrics.recordFailedNotification(login);
		log.error("Notification moved to DLT after retries: topic={}, partition={}, offset={}, login={}",
				record.topic(), record.partition(), record.offset(), login, exception);
	}

	@Override
	public void recoveryFailed(ConsumerRecord<?, ?> record, Exception original, Exception failure) {
		log.error("Notification DLT recovery failed: topic={}, partition={}, offset={}",
				record.topic(), record.partition(), record.offset(), failure);
	}
}
