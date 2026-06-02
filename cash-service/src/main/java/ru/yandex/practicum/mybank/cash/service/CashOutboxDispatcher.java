package ru.yandex.practicum.mybank.cash.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.mybank.cash.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.cash.entity.OutboxEvent;
import ru.yandex.practicum.mybank.cash.entity.OutboxStatus;
import ru.yandex.practicum.mybank.cash.repository.OutboxEventRepository;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class CashOutboxDispatcher {

	private static final Logger log = LoggerFactory.getLogger(CashOutboxDispatcher.class);
	private static final int MAX_ATTEMPTS = 5;

	private final OutboxEventRepository outboxEventRepository;
	private final CashRemoteService cashRemoteService;
	private final ObjectMapper objectMapper;

	public CashOutboxDispatcher(
			OutboxEventRepository outboxEventRepository,
			CashRemoteService cashRemoteService,
			ObjectMapper objectMapper
	) {
		this.outboxEventRepository = outboxEventRepository;
		this.cashRemoteService = cashRemoteService;
		this.objectMapper = objectMapper;
	}

	@Scheduled(fixedDelayString = "${app.outbox.dispatch-delay:PT5S}")
	public void dispatch() {
		List<OutboxEvent> events = outboxEventRepository.findTop20ByStatusInAndAttemptsLessThanOrderByCreatedAtAsc(
				List.of(OutboxStatus.NEW, OutboxStatus.FAILED),
				MAX_ATTEMPTS
		);
		for (OutboxEvent event : events) {
			dispatchEvent(event);
		}
	}

	private void dispatchEvent(OutboxEvent event) {
		try {
			CreateNotificationRequest request = objectMapper.readValue(event.getPayload(), CreateNotificationRequest.class);
			cashRemoteService.sendNotification(request);
			event.setStatus(OutboxStatus.SENT);
			event.setUpdatedAt(LocalDateTime.now());
		} catch (JsonProcessingException exception) {
			log.error("Failed to deserialize outbox event id={}: {}", event.getId(), exception.getMessage());
			markFailed(event);
		} catch (Exception exception) {
			log.error("Failed to dispatch outbox event id={}, eventType={}: {}",
					event.getId(), event.getEventType(), exception.getMessage());
			markFailed(event);
		}
		outboxEventRepository.save(event);
	}

	private void markFailed(OutboxEvent event) {
		event.setAttempts(event.getAttempts() + 1);
		event.setStatus(OutboxStatus.FAILED);
		event.setUpdatedAt(LocalDateTime.now());
	}

}
