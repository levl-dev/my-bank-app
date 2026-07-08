package ru.yandex.practicum.mybank.cash.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class CashMetrics {

	private static final String FAILED_WITHDRAWAL = "bank.cash.withdrawal.failed";

	private final MeterRegistry meterRegistry;

	public CashMetrics(MeterRegistry meterRegistry) {
		this.meterRegistry = meterRegistry;
	}

	public void recordFailedWithdrawal(String login) {
		meterRegistry.counter(FAILED_WITHDRAWAL, "login", login).increment();
	}
}
