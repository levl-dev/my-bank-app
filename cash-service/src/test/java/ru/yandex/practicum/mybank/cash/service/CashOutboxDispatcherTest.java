package ru.yandex.practicum.mybank.cash.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import ru.yandex.practicum.mybank.cash.entity.OutboxEvent;
import ru.yandex.practicum.mybank.cash.entity.OutboxStatus;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CashOutboxDispatcherTest {

	private static final String USER1 = "user1";
	private static final NotificationMessage NOTIFICATION_MESSAGE =
			new NotificationMessage(USER1, "CASH_DEPOSIT", "Test message");

	@Mock
	private OutboxProcessingService outboxProcessingService;

	@Mock
	private KafkaTemplate<String, NotificationMessage> kafkaTemplate;

	private CashOutboxDispatcher dispatcher;

	@BeforeEach
	void setUp() {
		dispatcher = new CashOutboxDispatcher(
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

	@Test
	void dispatchShouldRestoreInterruptFlagAndMarkEventAsFailed() throws Exception {
		OutboxEvent event = newEvent(OutboxStatus.IN_PROGRESS, 0);
		when(outboxProcessingService.claimBatch()).thenReturn(List.of(event));
		CompletableFuture<?> interruptedFuture = mock(CompletableFuture.class);
		when(interruptedFuture.get()).thenThrow(new InterruptedException("interrupted"));
		when(kafkaTemplate.send("bank.notifications", "1", NOTIFICATION_MESSAGE))
				.thenReturn((CompletableFuture) interruptedFuture);

		try {
			dispatcher.dispatch();

			assertTrue(Thread.currentThread().isInterrupted());
			verify(outboxProcessingService).markFailed(1L);
			verify(outboxProcessingService, never()).markSent(1L);
		} finally {
			Thread.interrupted();
		}
	}

	private OutboxEvent newEvent(OutboxStatus status, int attempts) throws Exception {
		OutboxEvent event = new OutboxEvent();
		event.setId(1L);
		event.setEventType("CASH_DEPOSIT");
		event.setPayload(new ObjectMapper().writeValueAsString(NOTIFICATION_MESSAGE));
		event.setStatus(status);
		event.setAttempts(attempts);
		event.setCreatedAt(LocalDateTime.now());
		event.setUpdatedAt(LocalDateTime.now());
		return event;
	}

}
