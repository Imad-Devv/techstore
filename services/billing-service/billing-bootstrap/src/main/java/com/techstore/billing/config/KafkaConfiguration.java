package com.techstore.billing.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfiguration {

    public static final String INVOICE_EVENTS_TOPIC = "invoice-events";

    @Bean
    public NewTopic invoiceEventsTopic() {
        return TopicBuilder.name(INVOICE_EVENTS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}