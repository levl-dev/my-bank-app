package ru.yandex.practicum.mybank.notification.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.function.Consumer;

public abstract class AbstractNotificationOutboxDispatcher {

	private final Logger log = LoggerFactory.getLogger(getClass());
	private final KafkaTemplate<String, NotificationMessage> kafkaTemplate;
	private final ObjectMapper objectMapper;
	private final String topic;

	protected AbstractNotificationOutboxDispatcher(
			KafkaTemplate<String, NotificationMessage> kafkaTemplate,
			ObjectMapper objectMapper,
			String topic
	) {
		this.kafkaTemplate = kafkaTemplate;
		this.objectMapper = objectMapper;
		this.topic = topic;
	}

	protected void dispatchEvent(
			Long eventId,
			String eventType,
			String payload,
			Consumer<Long> markSent,
			Consumer<Long> markFailed
	) {
		try {
			NotificationMessage message = objectMapper.readValue(payload, NotificationMessage.class);
			kafkaTemplate.send(topic, eventId.toString(), message).get();
			markSent.accept(eventId);
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			log.error("Interrupted while dispatching outbox event id={}, eventType={}",
					eventId, eventType, exception);
			markFailed.accept(eventId);
		} catch (JsonProcessingException exception) {
			log.error("Failed to deserialize outbox event id={}", eventId, exception);
			markFailed.accept(eventId);
		} catch (Exception exception) {
			log.error("Failed to dispatch outbox event id={}, eventType={}", eventId, eventType, exception);
			markFailed.accept(eventId);
		}
	}
}
