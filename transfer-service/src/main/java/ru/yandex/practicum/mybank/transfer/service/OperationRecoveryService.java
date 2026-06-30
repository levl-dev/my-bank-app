package ru.yandex.practicum.mybank.transfer.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.mybank.transfer.entity.OperationStatus;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class OperationRecoveryService {

	@PersistenceContext
	private EntityManager entityManager;

	private final Duration pendingTimeout;

	public OperationRecoveryService(@Value("${app.operation.pending-timeout:PT15M}") Duration pendingTimeout) {
		this.pendingTimeout = pendingTimeout;
	}

	@Transactional
	public int markStalePendingAsRecoveryRequired() {
		LocalDateTime threshold = LocalDateTime.now().minus(pendingTimeout);
		LocalDateTime now = LocalDateTime.now();
		return entityManager.createQuery(
				"UPDATE TransferOperation o SET o.status = :recoveryRequired, o.updatedAt = :now "
						+ "WHERE o.status = :pending AND o.createdAt < :threshold"
		)
				.setParameter("recoveryRequired", OperationStatus.RECOVERY_REQUIRED)
				.setParameter("pending", OperationStatus.PENDING)
				.setParameter("now", now)
				.setParameter("threshold", threshold)
				.executeUpdate();
	}

}
