package ru.yandex.practicum.mybank.transfer.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;

@Configuration
public class KafkaObservationConfig {

    @Autowired
    void enableKafkaTemplateObservation(KafkaTemplate<?, ?> kafkaTemplate) {
        kafkaTemplate.setObservationEnabled(true);
    }
}
