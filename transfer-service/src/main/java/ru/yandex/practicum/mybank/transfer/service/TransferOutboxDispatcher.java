package ru.yandex.practicum.mybank.transfer.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.mybank.transfer.entity.OutboxEvent;
import ru.yandex.practicum.mybank.notification.api.AbstractNotificationOutboxDispatcher;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;

import java.util.List;

@Component
public class TransferOutboxDispatcher extends AbstractNotificationOutboxDispatcher {

	private static final Logger log = LoggerFactory.getLogger(TransferOutboxDispatcher.class);

	private final OutboxProcessingService outboxProcessingService;

	public TransferOutboxDispatcher(
			OutboxProcessingService outboxProcessingService,
			KafkaTemplate<String, NotificationMessage> kafkaTemplate,
			ObjectMapper objectMapper,
			@Value("${app.kafka.notification-topic:bank.notifications}") String topic
	) {
		super(kafkaTemplate, objectMapper, topic);
		this.outboxProcessingService = outboxProcessingService;
	}

	@Scheduled(fixedDelayString = "${app.outbox.dispatch-delay:PT5S}")
	public void dispatch() {
		int recovered = outboxProcessingService.recoverStuckInProgress();
		if (recovered > 0) {
			log.warn("Recovered {} stuck IN_PROGRESS outbox events to FAILED", recovered);
		}

		List<OutboxEvent> events = outboxProcessingService.claimBatch();
		for (OutboxEvent event : events) {
			dispatchEvent(event.getId(), event.getEventType(), event.getPayload(),
					outboxProcessingService::markSent, outboxProcessingService::markFailed);
		}
	}
}
