package ru.yandex.practicum.mybank.transfer.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.mybank.transfer.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.transfer.entity.OutboxEvent;
import ru.yandex.practicum.mybank.transfer.entity.OutboxStatus;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferOutboxDispatcherTest {

	private static final String USER1 = "user1";
	private static final CreateNotificationRequest NOTIFICATION_REQUEST =
			new CreateNotificationRequest(USER1, "TRANSFER_SENT", "Test message");

	@Mock
	private OutboxProcessingService outboxProcessingService;

	@Mock
	private TransferRemoteService transferRemoteService;

	private TransferOutboxDispatcher dispatcher;

	@BeforeEach
	void setUp() {
		dispatcher = new TransferOutboxDispatcher(outboxProcessingService, transferRemoteService, new ObjectMapper());
	}

	@Test
	void dispatchShouldSendNotificationAndMarkEventAsSent() throws Exception {
		OutboxEvent event = newEvent(OutboxStatus.IN_PROGRESS, 0);
		when(outboxProcessingService.claimBatch()).thenReturn(List.of(event));

		dispatcher.dispatch();

		verify(outboxProcessingService).recoverStuckInProgress();
		verify(transferRemoteService).sendNotification(NOTIFICATION_REQUEST);
		verify(outboxProcessingService).markSent(1L);
	}

	@Test
	void dispatchShouldMarkEventAsFailedWhenNotificationFails() throws Exception {
		OutboxEvent event = newEvent(OutboxStatus.IN_PROGRESS, 0);
		when(outboxProcessingService.claimBatch()).thenReturn(List.of(event));
		doThrow(new RuntimeException("notifications unavailable"))
				.when(transferRemoteService).sendNotification(NOTIFICATION_REQUEST);

		dispatcher.dispatch();

		verify(outboxProcessingService).markFailed(1L);
	}

	private OutboxEvent newEvent(OutboxStatus status, int attempts) throws Exception {
		OutboxEvent event = new OutboxEvent();
		event.setId(1L);
		event.setEventType("TRANSFER_SENT");
		event.setPayload(new ObjectMapper().writeValueAsString(NOTIFICATION_REQUEST));
		event.setStatus(status);
		event.setAttempts(attempts);
		event.setCreatedAt(LocalDateTime.now());
		event.setUpdatedAt(LocalDateTime.now());
		return event;
	}

}
