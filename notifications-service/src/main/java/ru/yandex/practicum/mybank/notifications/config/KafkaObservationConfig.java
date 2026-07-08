package ru.yandex.practicum.mybank.notifications.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ContainerCustomizer;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;

@Configuration
public class KafkaObservationConfig {

    @Autowired
    void enableKafkaTemplateObservation(KafkaTemplate<?, ?> kafkaTemplate) {
        kafkaTemplate.setObservationEnabled(true);
    }

    @Bean
    ContainerCustomizer<Object, Object, ConcurrentMessageListenerContainer<Object, Object>>
            kafkaObservationContainerCustomizer() {
        return container -> container.getContainerProperties().setObservationEnabled(true);
    }
}
