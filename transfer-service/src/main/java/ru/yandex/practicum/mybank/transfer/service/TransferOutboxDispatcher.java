package ru.yandex.practicum.mybank.transfer.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.mybank.transfer.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.transfer.entity.OutboxEvent;

import java.util.List;

@Component
public class TransferOutboxDispatcher {

	private static final Logger log = LoggerFactory.getLogger(TransferOutboxDispatcher.class);

	private final OutboxProcessingService outboxProcessingService;
	private final TransferRemoteService transferRemoteService;
	private final ObjectMapper objectMapper;

	public TransferOutboxDispatcher(
			OutboxProcessingService outboxProcessingService,
			TransferRemoteService transferRemoteService,
			ObjectMapper objectMapper
	) {
		this.outboxProcessingService = outboxProcessingService;
		this.transferRemoteService = transferRemoteService;
		this.objectMapper = objectMapper;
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
			CreateNotificationRequest request = objectMapper.readValue(event.getPayload(), CreateNotificationRequest.class);
			transferRemoteService.sendNotification(request);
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
