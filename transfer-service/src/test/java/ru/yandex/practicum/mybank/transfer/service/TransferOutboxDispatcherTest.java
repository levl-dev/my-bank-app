package ru.yandex.practicum.mybank.transfer.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.mybank.transfer.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.transfer.entity.OutboxEvent;
import ru.yandex.practicum.mybank.transfer.entity.OutboxStatus;
import ru.yandex.practicum.mybank.transfer.repository.OutboxEventRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferOutboxDispatcherTest {

	private static final String USER1 = "user1";
	private static final String USER2 = "user2";
	private static final CreateNotificationRequest NOTIFICATION_REQUEST =
			new CreateNotificationRequest(USER1, "TRANSFER_SENT", "Test message");

	@Mock
	private OutboxEventRepository outboxEventRepository;

	@Mock
	private TransferRemoteService transferRemoteService;

	private TransferOutboxDispatcher dispatcher;

	@BeforeEach
	void setUp() {
		dispatcher = new TransferOutboxDispatcher(outboxEventRepository, transferRemoteService, new ObjectMapper());
	}

	@Test
	void dispatchShouldSendNotificationAndMarkEventAsSent() throws Exception {
		OutboxEvent event = newEvent(OutboxStatus.NEW, 0);
		when(outboxEventRepository.findTop20ByStatusInAndAttemptsLessThanOrderByCreatedAtAsc(
				eq(List.of(OutboxStatus.NEW, OutboxStatus.FAILED)), eq(5)))
				.thenReturn(List.of(event));

		dispatcher.dispatch();

		verify(transferRemoteService).sendNotification(NOTIFICATION_REQUEST);
		ArgumentCaptor<OutboxEvent> eventCaptor = ArgumentCaptor.forClass(OutboxEvent.class);
		verify(outboxEventRepository).save(eventCaptor.capture());
		assertEquals(OutboxStatus.SENT, eventCaptor.getValue().getStatus());
		assertEquals(0, eventCaptor.getValue().getAttempts());
	}

	@Test
	void dispatchShouldMarkEventAsFailedWhenNotificationFails() throws Exception {
		OutboxEvent event = newEvent(OutboxStatus.NEW, 0);
		when(outboxEventRepository.findTop20ByStatusInAndAttemptsLessThanOrderByCreatedAtAsc(
				eq(List.of(OutboxStatus.NEW, OutboxStatus.FAILED)), eq(5)))
				.thenReturn(List.of(event));
		doThrow(new RuntimeException("notifications unavailable"))
				.when(transferRemoteService).sendNotification(NOTIFICATION_REQUEST);

		dispatcher.dispatch();

		ArgumentCaptor<OutboxEvent> eventCaptor = ArgumentCaptor.forClass(OutboxEvent.class);
		verify(outboxEventRepository).save(eventCaptor.capture());
		assertEquals(OutboxStatus.FAILED, eventCaptor.getValue().getStatus());
		assertEquals(1, eventCaptor.getValue().getAttempts());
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
