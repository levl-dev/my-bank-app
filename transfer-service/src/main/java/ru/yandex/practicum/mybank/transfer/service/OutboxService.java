package ru.yandex.practicum.mybank.transfer.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mybank.transfer.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.transfer.entity.OutboxEvent;
import ru.yandex.practicum.mybank.transfer.entity.OutboxStatus;
import ru.yandex.practicum.mybank.transfer.repository.OutboxEventRepository;

import java.time.LocalDateTime;

@Service
public class OutboxService {

	private final OutboxEventRepository outboxEventRepository;
	private final ObjectMapper objectMapper;

	public OutboxService(OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper) {
		this.outboxEventRepository = outboxEventRepository;
		this.objectMapper = objectMapper;
	}

	public void saveNotificationEvent(String eventType, CreateNotificationRequest request) {
		try {
			String payload = objectMapper.writeValueAsString(request);
			LocalDateTime now = LocalDateTime.now();
			OutboxEvent event = new OutboxEvent();
			event.setEventType(eventType);
			event.setPayload(payload);
			event.setStatus(OutboxStatus.NEW);
			event.setAttempts(0);
			event.setCreatedAt(now);
			event.setUpdatedAt(now);
			outboxEventRepository.save(event);
		} catch (JsonProcessingException exception) {
			throw new IllegalStateException("Failed to serialize notification event", exception);
		}
	}

}
