package ru.yandex.practicum.mybank.notifications.config;

import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;

@Configuration
public class KafkaErrorHandlerConfig {
	@Bean
	DefaultErrorHandler notificationErrorHandler(
			KafkaTemplate<String, NotificationMessage> kafkaTemplate,
			@Value("${app.kafka.notification-dlt-topic:bank.notifications.DLT}") String dltTopic,
			NotificationRetryListener retryListener
	) {
		DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
				kafkaTemplate,
				(record, exception) -> new TopicPartition(dltTopic, record.partition())
		);
		DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 2L));
		errorHandler.setRetryListeners(retryListener);
		return errorHandler;
	}
}
