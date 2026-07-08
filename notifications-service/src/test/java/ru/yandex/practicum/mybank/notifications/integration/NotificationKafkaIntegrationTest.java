package ru.yandex.practicum.mybank.notifications.integration;

import io.micrometer.core.instrument.MeterRegistry;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.ConfluentKafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.yandex.practicum.mybank.notification.api.NotificationMessage;
import ru.yandex.practicum.mybank.notifications.entity.Notification;
import ru.yandex.practicum.mybank.notifications.repository.NotificationRepository;

import java.time.Duration;
import java.util.UUID;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("kafka-test")
@Testcontainers
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class NotificationKafkaIntegrationTest {

	private static final String TOPIC = "notifications-consumer-" + UUID.randomUUID();
	private static final String DLT_TOPIC = TOPIC + ".DLT";
	private static final String GROUP_ID = "notifications-test-" + UUID.randomUUID();

	@Container
	static ConfluentKafkaContainer kafka = new ConfluentKafkaContainer("confluentinc/cp-kafka:7.8.0");

	@Container
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

	@DynamicPropertySource
	static void configureProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
		registry.add("spring.kafka.consumer.group-id", () -> GROUP_ID);
		registry.add("app.kafka.notification-topic", () -> TOPIC);
		registry.add("app.kafka.notification-dlt-topic", () -> DLT_TOPIC);
		registry.add("spring.datasource.url", postgres::getJdbcUrl);
		registry.add("spring.datasource.username", postgres::getUsername);
		registry.add("spring.datasource.password", postgres::getPassword);
	}

	@Autowired
	private KafkaTemplate<String, NotificationMessage> kafkaTemplate;

	@Autowired
	private NotificationRepository notificationRepository;

	@Autowired
	private MeterRegistry meterRegistry;

	@BeforeEach
	void setUp() {
		notificationRepository.deleteAll();
	}

	@Test
	void listenerShouldSaveNotificationReceivedFromKafka() throws Exception {
		NotificationMessage message = new NotificationMessage(
				"user1", "CASH_WITHDRAW", "Withdraw completed: 50"
		);

		kafkaTemplate.send(TOPIC, "event-1", message).get();

		await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
			assertEquals(1, notificationRepository.count());
			Notification saved = notificationRepository.findAll().getFirst();
			assertEquals("user1", saved.getRecipientLogin());
			assertEquals("CASH_WITHDRAW", saved.getType());
			assertEquals("Withdraw completed: 50", saved.getMessage());
		});
	}

	@Test
	void poisonMessageShouldGoToDltAndNotBlockFollowingMessage() throws Exception {
		NotificationMessage poison = new NotificationMessage("", "CASH_WITHDRAW", "Invalid recipient");
		NotificationMessage valid = new NotificationMessage("user2", "CASH_DEPOSIT", "Deposit completed: 100");

		try (KafkaConsumer<String, NotificationMessage> dltConsumer = createConsumer()) {
			dltConsumer.subscribe(Collections.singleton(DLT_TOPIC));
			kafkaTemplate.send(TOPIC, "poison-event", poison).get();
			kafkaTemplate.send(TOPIC, "valid-event", valid).get();

			await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {
				assertEquals(1, notificationRepository.count());
				assertEquals("user2", notificationRepository.findAll().getFirst().getRecipientLogin());
			});

			AtomicReference<ConsumerRecord<String, NotificationMessage>> dltRecord = new AtomicReference<>();
			await().atMost(Duration.ofSeconds(15)).until(() -> {
				for (ConsumerRecord<String, NotificationMessage> record : dltConsumer.poll(Duration.ofMillis(500))) {
					dltRecord.compareAndSet(null, record);
				}
				return dltRecord.get() != null;
			});
			assertEquals("poison-event", dltRecord.get().key());
			assertEquals("", dltRecord.get().value().recipientLogin());
			assertEquals(1.0, meterRegistry.get("bank.notification.failed")
					.tag("login", "unknown").counter().count());
		}
	}

	private KafkaConsumer<String, NotificationMessage> createConsumer() {
		Map<String, Object> properties = new HashMap<>();
		properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
		properties.put(ConsumerConfig.GROUP_ID_CONFIG, "notifications-dlt-test-" + UUID.randomUUID());
		properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
		return new KafkaConsumer<>(properties, new StringDeserializer(),
				new JsonDeserializer<>(NotificationMessage.class, false));
	}
}
