package ru.yandex.practicum.mybank.accounts.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.context.annotation.Profile;

@Configuration
@EnableJpaAuditing
@Profile("!contract-test")
public class JpaAuditingConfig {
}
