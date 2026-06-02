package ru.yandex.practicum.mybank.cash.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.mybank.cash.dto.CreateNotificationRequest;
import ru.yandex.practicum.mybank.cash.entity.OutboxEvent;
import ru.yandex.practicum.mybank.cash.entity.OutboxStatus;
import ru.yandex.practicum.mybank.cash.repository.OutboxEventRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CashOutboxDispatcherTest {

	private static final String USER1 = "user1";
	private static final CreateNotificationRequest NOTIFICATION_REQUEST =
			new CreateNotificationRequest(USER1, "CASH_DEPOSIT", "Test message");

	@Mock
	private OutboxEventRepository outboxEventRepository;

	@Mock
	private CashRemoteService cashRemoteService;

	private CashOutboxDispatcher dispatcher;

	@BeforeEach
	void setUp() {
		dispatcher = new CashOutboxDispatcher(outboxEventRepository, cashRemoteService, new ObjectMapper());
	}

	@Test
	void dispatchShouldSendNotificationAndMarkEventAsSent() throws Exception {
		OutboxEvent event = newEvent(OutboxStatus.NEW, 0);
		when(outboxEventRepository.findTop20ByStatusInAndAttemptsLessThanOrderByCreatedAtAsc(
				eq(List.of(OutboxStatus.NEW, OutboxStatus.FAILED)), eq(5)))
				.thenReturn(List.of(event));

		dispatcher.dispatch();

		verify(cashRemoteService).sendNotification(NOTIFICATION_REQUEST);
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
				.when(cashRemoteService).sendNotification(NOTIFICATION_REQUEST);

		dispatcher.dispatch();

		ArgumentCaptor<OutboxEvent> eventCaptor = ArgumentCaptor.forClass(OutboxEvent.class);
		verify(outboxEventRepository).save(eventCaptor.capture());
		assertEquals(OutboxStatus.FAILED, eventCaptor.getValue().getStatus());
		assertEquals(1, eventCaptor.getValue().getAttempts());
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
