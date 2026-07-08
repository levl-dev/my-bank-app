package ru.yandex.practicum.mybank.cash.metrics;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CashMetricsTest {

	@Test
	void shouldIncrementFailedWithdrawalForLogin() {
		SimpleMeterRegistry registry = new SimpleMeterRegistry();
		CashMetrics metrics = new CashMetrics(registry);

		metrics.recordFailedWithdrawal("ivan");

		assertEquals(1.0, registry.get("bank.cash.withdrawal.failed")
				.tag("login", "ivan").counter().count());
	}
}
