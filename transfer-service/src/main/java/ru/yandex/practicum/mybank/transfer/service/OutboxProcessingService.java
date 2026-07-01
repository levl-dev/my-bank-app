package ru.yandex.practicum.mybank.transfer.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.mybank.transfer.entity.OutboxEvent;
import ru.yandex.practicum.mybank.transfer.entity.OutboxStatus;
import ru.yandex.practicum.mybank.transfer.repository.OutboxEventRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OutboxProcessingService {

	@PersistenceContext
	private EntityManager entityManager;

	private final OutboxEventRepository outboxEventRepository;
	private final int batchSize;
	private final int maxAttempts;
	private final Duration inProgressTimeout;

	public OutboxProcessingService(
			OutboxEventRepository outboxEventRepository,
			@Value("${app.outbox.batch-size:20}") int batchSize,
			@Value("${app.outbox.max-attempts:5}") int maxAttempts,
			@Value("${app.outbox.in-progress-timeout:PT5M}") Duration inProgressTimeout
	) {
		this.outboxEventRepository = outboxEventRepository;
		this.batchSize = batchSize;
		this.maxAttempts = maxAttempts;
		this.inProgressTimeout = inProgressTimeout;
	}

	@Transactional
	public List<OutboxEvent> claimBatch() {
		@SuppressWarnings("unchecked")
		List<Long> ids = entityManager.createNativeQuery(
				"SELECT id FROM outbox_events WHERE status IN ('NEW', 'FAILED') AND attempts < :maxAttempts "
						+ "ORDER BY created_at ASC LIMIT :batchSize FOR UPDATE SKIP LOCKED"
		)
				.setParameter("maxAttempts", maxAttempts)
				.setParameter("batchSize", batchSize)
				.getResultList();

		if (ids.isEmpty()) {
			return List.of();
		}

		List<OutboxEvent> events = entityManager.createQuery(
				"SELECT e FROM OutboxEvent e WHERE e.id IN :ids", OutboxEvent.class
		)
				.setParameter("ids", ids)
				.getResultList();

		LocalDateTime now = LocalDateTime.now();
		for (OutboxEvent event : events) {
			event.setStatus(OutboxStatus.IN_PROGRESS);
			event.setUpdatedAt(now);
		}
		entityManager.flush();
		return events;
	}

	@Transactional
	public void markSent(Long eventId) {
		OutboxEvent event = outboxEventRepository.findById(eventId)
				.orElseThrow(() -> new IllegalStateException("Outbox event not found: " + eventId));
		event.setStatus(OutboxStatus.SENT);
		event.setUpdatedAt(LocalDateTime.now());
	}

	@Transactional
	public void markFailed(Long eventId) {
		OutboxEvent event = outboxEventRepository.findById(eventId)
				.orElseThrow(() -> new IllegalStateException("Outbox event not found: " + eventId));
		event.setAttempts(event.getAttempts() + 1);
		event.setStatus(OutboxStatus.FAILED);
		event.setUpdatedAt(LocalDateTime.now());
	}

	@Transactional
	public int recoverStuckInProgress() {
		LocalDateTime threshold = LocalDateTime.now().minus(inProgressTimeout);
		LocalDateTime now = LocalDateTime.now();
		return entityManager.createQuery(
				"UPDATE OutboxEvent e SET e.status = :failed, e.attempts = e.attempts + 1, e.updatedAt = :now "
						+ "WHERE e.status = :inProgress AND e.updatedAt < :threshold"
		)
				.setParameter("failed", OutboxStatus.FAILED)
				.setParameter("inProgress", OutboxStatus.IN_PROGRESS)
				.setParameter("now", now)
				.setParameter("threshold", threshold)
				.executeUpdate();
	}

}
