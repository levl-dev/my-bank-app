package ru.yandex.practicum.mybank.transfer.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class TransferMetrics {

	private static final String FAILED_TRANSFER = "bank.transfer.failed";

	private final MeterRegistry meterRegistry;

	public TransferMetrics(MeterRegistry meterRegistry) {
		this.meterRegistry = meterRegistry;
	}

	public void recordFailedTransfer(String sender, String recipient) {
		meterRegistry.counter(FAILED_TRANSFER, "sender", sender, "recipient", recipient).increment();
	}
}
