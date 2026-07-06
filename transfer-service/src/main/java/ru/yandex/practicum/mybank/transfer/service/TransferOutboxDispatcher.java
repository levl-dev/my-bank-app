package ru.yandex.practicum.mybank.transfer.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.mybank.transfer.entity.OutboxEvent;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;

import java.util.List;

@Component
public class TransferOutboxDispatcher {

	private static final Logger log = LoggerFactory.getLogger(TransferOutboxDispatcher.class);

	private final OutboxProcessingService outboxProcessingService;
	private final KafkaTemplate<String, NotificationMessage> kafkaTemplate;
	private final ObjectMapper objectMapper;
	private final String topic;

	public TransferOutboxDispatcher(
			OutboxProcessingService outboxProcessingService,
			KafkaTemplate<String, NotificationMessage> kafkaTemplate,
			ObjectMapper objectMapper,
			@Value("${app.kafka.notification-topic:bank.notifications}") String topic
	) {
		this.outboxProcessingService = outboxProcessingService;
		this.kafkaTemplate = kafkaTemplate;
		this.objectMapper = objectMapper;
		this.topic = topic;
	}

	@Scheduled(fixedDelayString = "${app.outbox.dispatch-delay:PT5S}")
	public void dispatch() {
		int recovered = outboxProcessingService.recoverStuckInProgress();
		if (recovered > 0) {
			log.warn("Recovered {} stuck IN_PROGRESS outbox events to FAILED", recovered);
		}

		List<OutboxEvent> events = outboxProcessingService.claimBatch();
		for (OutboxEvent event : events) {
			dispatchEvent(event);
		}
	}

	private void dispatchEvent(OutboxEvent event) {
		try {
			NotificationMessage message = objectMapper.readValue(event.getPayload(), NotificationMessage.class);
			kafkaTemplate.send(topic, event.getId().toString(), message).get();
			outboxProcessingService.markSent(event.getId());
		} catch (JsonProcessingException exception) {
			log.error("Failed to deserialize outbox event id={}: {}", event.getId(), exception.getMessage());
			outboxProcessingService.markFailed(event.getId());
		} catch (Exception exception) {
			log.error("Failed to dispatch outbox event id={}, eventType={}: {}",
					event.getId(), event.getEventType(), exception.getMessage());
			outboxProcessingService.markFailed(event.getId());
		}
	}

}
