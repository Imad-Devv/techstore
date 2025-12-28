package com.techstore.order.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Kafka Topics Configuration
 */
@Configuration
public class KafkaConfiguration {

    public static final String ORDER_EVENTS_TOPIC = "order-events";
    public static final String ORDER_STATUS_EVENTS_TOPIC = "order-status-events";

    @Bean
    public NewTopic orderEventsTopic() {
        return TopicBuilder.name(ORDER_EVENTS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderStatusEventsTopic() {
        return TopicBuilder.name(ORDER_STATUS_EVENTS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}