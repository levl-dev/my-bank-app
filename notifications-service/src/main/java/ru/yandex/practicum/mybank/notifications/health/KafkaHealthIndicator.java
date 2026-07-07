package ru.yandex.practicum.mybank.notifications.health;

import org.apache.kafka.clients.admin.AdminClient;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Component("kafkaHealthIndicator")
public class KafkaHealthIndicator implements HealthIndicator {

	private static final Duration TIMEOUT = Duration.ofSeconds(3);

	private final AdminClient adminClient;

	public KafkaHealthIndicator(AdminClient adminClient) {
		this.adminClient = adminClient;
	}

	@Override
	public Health health() {
		try {
			String clusterId = adminClient.describeCluster()
					.clusterId()
					.get(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);

			return Health.up()
					.withDetail("clusterId", clusterId)
					.build();
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			return Health.down(exception).build();
		} catch (Exception exception) {
			return Health.down(exception).build();
		}
	}
}