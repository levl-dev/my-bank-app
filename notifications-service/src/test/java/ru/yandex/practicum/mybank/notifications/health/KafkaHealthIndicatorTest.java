package ru.yandex.practicum.mybank.notifications.health;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.DescribeClusterResult;
import org.apache.kafka.common.KafkaFuture;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Status;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class KafkaHealthIndicatorTest {

	@Test
	void shouldBeUpWhenKafkaIsAvailable() {
		AdminClient adminClient = mock(AdminClient.class);
		DescribeClusterResult result = mock(DescribeClusterResult.class);
		when(adminClient.describeCluster()).thenReturn(result);
		when(result.clusterId()).thenReturn(KafkaFuture.completedFuture("test-cluster"));

		assertEquals(Status.UP, new KafkaHealthIndicator(adminClient).health().getStatus());
	}

	@Test
	void shouldBeDownWhenKafkaIsUnavailable() {
		AdminClient adminClient = mock(AdminClient.class);
		DescribeClusterResult result = mock(DescribeClusterResult.class);
		KafkaFuture<String> failed = mock(KafkaFuture.class);
		when(adminClient.describeCluster()).thenReturn(result);
		when(result.clusterId()).thenReturn(failed);
		try {
			when(failed.get(3000L, TimeUnit.MILLISECONDS))
					.thenThrow(new ExecutionException(new IllegalStateException("Kafka unavailable")));
		} catch (Exception exception) {
			throw new AssertionError(exception);
		}

		assertEquals(Status.DOWN, new KafkaHealthIndicator(adminClient).health().getStatus());
	}
}
