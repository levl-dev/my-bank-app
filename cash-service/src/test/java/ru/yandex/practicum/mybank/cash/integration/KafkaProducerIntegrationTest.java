package ru.yandex.practicum.mybank.cash.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.ConfluentKafkaContainer;
import ru.yandex.practicum.mybank.cash.entity.OutboxEvent;
import ru.yandex.practicum.mybank.cash.entity.OutboxStatus;
import ru.yandex.practicum.mybank.cash.service.CashOutboxDispatcher;
import ru.yandex.practicum.mybank.cash.service.OutboxProcessingService;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(
		classes = KafkaProducerIntegrationTest.TestApplication.class,
		properties = {
				"spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
				"spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer",
				"spring.kafka.producer.acks=all",
				"spring.kafka.producer.retries=10"
		}
)
@Testcontainers
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class KafkaProducerIntegrationTest {

	private static final String TOPIC = "cash-notifications-" + UUID.randomUUID();

	@Container
	static ConfluentKafkaContainer kafka = new ConfluentKafkaContainer("confluentinc/cp-kafka:7.8.0");

	@DynamicPropertySource
	static void configureKafka(DynamicPropertyRegistry registry) {
		registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
	}

	@org.springframework.beans.factory.annotation.Autowired
	private KafkaTemplate<String, NotificationMessage> kafkaTemplate;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void shouldSendNotificationMessageToKafka() throws Exception {
		NotificationMessage expected = new NotificationMessage(
				"user1", "CASH_DEPOSIT", "Deposit completed: 200"
		);
		OutboxEvent event = createOutboxEvent(42L, expected);
		OutboxProcessingService outboxProcessingService = Mockito.mock(OutboxProcessingService.class);
		when(outboxProcessingService.claimBatch()).thenReturn(List.of(event));
		CashOutboxDispatcher dispatcher = new CashOutboxDispatcher(
				outboxProcessingService, kafkaTemplate, objectMapper, TOPIC
		);

		dispatcher.dispatch();

		try (KafkaConsumer<String, NotificationMessage> consumer = createConsumer()) {
			consumer.subscribe(Collections.singleton(TOPIC));
			AtomicReference<ConsumerRecord<String, NotificationMessage>> received = new AtomicReference<>();
			await().atMost(Duration.ofSeconds(15)).until(() -> {
				for (ConsumerRecord<String, NotificationMessage> candidate : consumer.poll(Duration.ofMillis(500))) {
					received.compareAndSet(null, candidate);
				}
				return received.get() != null;
			});
			ConsumerRecord<String, NotificationMessage> record = received.get();

			assertNotNull(record, "Notification was not received from Kafka");
			assertEquals("42", record.key());
			assertEquals("user1", record.value().recipientLogin());
			assertEquals("CASH_DEPOSIT", record.value().type());
			assertEquals("Deposit completed: 200", record.value().message());
		}

		verify(outboxProcessingService).markSent(42L);
		verify(outboxProcessingService, never()).markFailed(42L);
	}

	private OutboxEvent createOutboxEvent(long id, NotificationMessage message) throws Exception {
		OutboxEvent event = new OutboxEvent();
		event.setId(id);
		event.setEventType(message.type());
		event.setPayload(objectMapper.writeValueAsString(message));
		event.setStatus(OutboxStatus.IN_PROGRESS);
		event.setAttempts(0);
		event.setCreatedAt(LocalDateTime.now());
		event.setUpdatedAt(LocalDateTime.now());
		return event;
	}

	private KafkaConsumer<String, NotificationMessage> createConsumer() {
		Map<String, Object> properties = new HashMap<>();
		properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
		properties.put(ConsumerConfig.GROUP_ID_CONFIG, "cash-producer-test-" + UUID.randomUUID());
		properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
		return new KafkaConsumer<>(properties, new StringDeserializer(),
				new JsonDeserializer<>(NotificationMessage.class, false));
	}

	@SpringBootConfiguration
	@ImportAutoConfiguration(KafkaAutoConfiguration.class)
	static class TestApplication {
	}
}
