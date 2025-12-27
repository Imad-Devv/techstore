package com.techstore.product.config;

import com.techstore.product.domain.port.EventPublisherPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.Mockito.mock;

/**
 * Test configuration to provide mocks for external dependencies
 */
@TestConfiguration
@Profile("test")
@Slf4j
public class TestConfig {

    /**
     * Mock EventPublisher for tests (no Kafka needed)
     */
    @Bean
    @Primary
    public EventPublisherPort mockEventPublisher() {
        return event -> {
            log.info("Mock: Publishing event {}", event.getClass().getSimpleName());
            // Do nothing - just log
        };
    }

    /**
     * Mock KafkaTemplate to avoid Kafka dependency in tests
     */
    @Bean
    @Primary
    public KafkaTemplate<String, Object> mockKafkaTemplate() {
        return mock(KafkaTemplate.class);
    }
}