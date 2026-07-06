package ru.yandex.practicum.mybank.transfer.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;
import ru.yandex.practicum.mybank.transfer.entity.OutboxEvent;
import ru.yandex.practicum.mybank.transfer.entity.OutboxStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferOutboxDispatcherTest {

	private static final String USER1 = "user1";
	private static final NotificationMessage NOTIFICATION_MESSAGE =
			new NotificationMessage(USER1, "TRANSFER_SENT", "Test message");

	@Mock
	private OutboxProcessingService outboxProcessingService;

	@Mock
	private KafkaTemplate<String, NotificationMessage> kafkaTemplate;

	private TransferOutboxDispatcher dispatcher;

	@BeforeEach
	void setUp() {
		dispatcher = new TransferOutboxDispatcher(
				outboxProcessingService, kafkaTemplate, new ObjectMapper(), "bank.notifications"
		);
	}

	@Test
	void dispatchShouldSendNotificationAndMarkEventAsSent() throws Exception {
		OutboxEvent event = newEvent(OutboxStatus.IN_PROGRESS, 0);
		when(outboxProcessingService.claimBatch()).thenReturn(List.of(event));
		when(kafkaTemplate.send("bank.notifications", "1", NOTIFICATION_MESSAGE))
				.thenReturn(CompletableFuture.completedFuture(null));

		dispatcher.dispatch();

		verify(outboxProcessingService).recoverStuckInProgress();
		verify(kafkaTemplate).send("bank.notifications", "1", NOTIFICATION_MESSAGE);
		verify(outboxProcessingService).markSent(1L);
	}

	@Test
	void dispatchShouldMarkEventAsFailedWhenNotificationFails() throws Exception {
		OutboxEvent event = newEvent(OutboxStatus.IN_PROGRESS, 0);
		when(outboxProcessingService.claimBatch()).thenReturn(List.of(event));
		when(kafkaTemplate.send("bank.notifications", "1", NOTIFICATION_MESSAGE))
				.thenReturn(CompletableFuture.failedFuture(new RuntimeException("Kafka unavailable")));

		dispatcher.dispatch();

		verify(outboxProcessingService).markFailed(1L);
	}

	private OutboxEvent newEvent(OutboxStatus status, int attempts) throws Exception {
		OutboxEvent event = new OutboxEvent();
		event.setId(1L);
		event.setEventType("TRANSFER_SENT");
		event.setPayload(new ObjectMapper().writeValueAsString(NOTIFICATION_MESSAGE));
		event.setStatus(status);
		event.setAttempts(attempts);
		event.setCreatedAt(LocalDateTime.now());
		event.setUpdatedAt(LocalDateTime.now());
		return event;
	}

}
