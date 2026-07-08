package ru.yandex.practicum.mybank.transfer.metrics;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransferMetricsTest {

	@Test
	void shouldIncrementFailedTransferForSenderAndRecipient() {
		SimpleMeterRegistry registry = new SimpleMeterRegistry();
		TransferMetrics metrics = new TransferMetrics(registry);

		metrics.recordFailedTransfer("ivan", "petr");

		assertEquals(1.0, registry.get("bank.transfer.failed")
				.tag("sender", "ivan").tag("recipient", "petr").counter().count());
	}
}
