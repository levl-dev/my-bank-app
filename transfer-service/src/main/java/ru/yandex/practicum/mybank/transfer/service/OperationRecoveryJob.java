package ru.yandex.practicum.mybank.transfer.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OperationRecoveryJob {

	private static final Logger log = LoggerFactory.getLogger(OperationRecoveryJob.class);

	private final OperationRecoveryService operationRecoveryService;

	public OperationRecoveryJob(OperationRecoveryService operationRecoveryService) {
		this.operationRecoveryService = operationRecoveryService;
	}

	@Scheduled(fixedDelayString = "${app.outbox.dispatch-delay:PT5S}")
	public void recoverStalePendingOperations() {
		int recovered = operationRecoveryService.markStalePendingAsRecoveryRequired();
		if (recovered > 0) {
			log.warn("Marked {} stale PENDING transfer operations as RECOVERY_REQUIRED", recovered);
		}
	}

}
