package ru.yandex.practicum.mybank.cash.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.mybank.cash.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.cash.entity.OutboxEvent;
import ru.yandex.practicum.mybank.cash.entity.OutboxStatus;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CashOutboxDispatcherTest {

	private static final String USER1 = "user1";
	private static final CreateNotificationRequest NOTIFICATION_REQUEST =
			new CreateNotificationRequest(USER1, "CASH_DEPOSIT", "Test message");

	@Mock
	private OutboxProcessingService outboxProcessingService;

	@Mock
	private CashRemoteService cashRemoteService;

	private CashOutboxDispatcher dispatcher;

	@BeforeEach
	void setUp() {
		dispatcher = new CashOutboxDispatcher(outboxProcessingService, cashRemoteService, new ObjectMapper());
	}

	@Test
	void dispatchShouldSendNotificationAndMarkEventAsSent() throws Exception {
		OutboxEvent event = newEvent(OutboxStatus.IN_PROGRESS, 0);
		when(outboxProcessingService.claimBatch()).thenReturn(List.of(event));

		dispatcher.dispatch();

		verify(outboxProcessingService).recoverStuckInProgress();
		verify(cashRemoteService).sendNotification(NOTIFICATION_REQUEST);
		verify(outboxProcessingService).markSent(1L);
	}

	@Test
	void dispatchShouldMarkEventAsFailedWhenNotificationFails() throws Exception {
		OutboxEvent event = newEvent(OutboxStatus.IN_PROGRESS, 0);
		when(outboxProcessingService.claimBatch()).thenReturn(List.of(event));
		doThrow(new RuntimeException("notifications unavailable"))
				.when(cashRemoteService).sendNotification(NOTIFICATION_REQUEST);

		dispatcher.dispatch();

		verify(outboxProcessingService).markFailed(1L);
	}

	private OutboxEvent newEvent(OutboxStatus status, int attempts) throws Exception {
		OutboxEvent event = new OutboxEvent();
		event.setId(1L);
		event.setEventType("CASH_DEPOSIT");
		event.setPayload(new ObjectMapper().writeValueAsString(NOTIFICATION_REQUEST));
		event.setStatus(status);
		event.setAttempts(attempts);
		event.setCreatedAt(LocalDateTime.now());
		event.setUpdatedAt(LocalDateTime.now());
		return event;
	}

}
