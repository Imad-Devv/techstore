package com.techstore.billing.infrastructure.messaging.publisher;

import com.techstore.billing.domain.event.InvoiceCreatedEvent;
import com.techstore.billing.domain.port.EventPublisherPort;
import com.techstore.billing.infrastructure.messaging.dto.InvoiceCreatedEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka adapter for publishing domain events
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaEventPublisher implements EventPublisherPort {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String INVOICE_EVENTS_TOPIC = "invoice-events";

    @Override
    public void publish(Object event) {
        if (event instanceof InvoiceCreatedEvent invoiceCreatedEvent) {
            publishInvoiceCreatedEvent(invoiceCreatedEvent);
        } else {
            log.warn("Unknown event type: {}", event.getClass().getName());
        }
    }

    private void publishInvoiceCreatedEvent(InvoiceCreatedEvent event) {
        InvoiceCreatedEventDto dto = InvoiceCreatedEventDto.builder()
                .eventId(event.getEventId())
                .eventType(event.getEventType())
                .occurredOn(event.getOccurredOn())
                .invoiceId(event.getAggregateId())
                .invoiceNumber(event.getInvoiceNumber())
                .orderId(event.getOrderId())
                .customerId(event.getCustomerId())
                .totalWithTax(event.getTotalWithTax().getAmount())
                .currency(event.getTotalWithTax().getCurrency().getCurrencyCode())
                .build();

        String key = event.getAggregateId().toString();

        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(INVOICE_EVENTS_TOPIC, key, dto);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish InvoiceCreatedEvent for invoice: {}",
                        event.getInvoiceNumber(), ex);
            } else {
                log.info("Published InvoiceCreatedEvent for invoice: {} to partition: {}",
                        event.getInvoiceNumber(),
                        result.getRecordMetadata().partition());
            }
        });
    }
}