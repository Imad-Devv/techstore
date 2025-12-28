package com.techstore.order.infrastructure.messaging.publisher;

import com.techstore.order.config.KafkaConfiguration;
import com.techstore.order.domain.port.EventPublisherPort;
import com.techstore.order.domain.event.*;
import com.techstore.order.infrastructure.messaging.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Kafka adapter for publishing domain events.
 * Converts domain events to DTOs and publishes to Kafka topics.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaEventPublisher implements EventPublisherPort {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void publish(Object event) {
        if (event instanceof OrderCreatedEvent orderCreatedEvent) {
            publishOrderCreatedEvent(orderCreatedEvent);
        } else if (event instanceof OrderConfirmedEvent orderConfirmedEvent) {
            publishOrderStatusEvent(orderConfirmedEvent);
        } else if (event instanceof OrderCancelledEvent orderCancelledEvent) {
            publishOrderStatusEvent(orderCancelledEvent);
        } else if (event instanceof OrderShippedEvent orderShippedEvent) {
            publishOrderStatusEvent(orderShippedEvent);
        } else if (event instanceof OrderDeliveredEvent orderDeliveredEvent) {
            publishOrderStatusEvent(orderDeliveredEvent);
        } else {
            log.warn("Unknown event type: {}", event.getClass().getName());
        }
    }

    private void publishOrderCreatedEvent(OrderCreatedEvent event) {
        OrderCreatedEventDto dto = OrderCreatedEventDto.builder()
                .eventId(event.getEventId())
                .eventType(event.getEventType())
                .occurredOn(event.getOccurredOn())
                .orderId(event.getAggregateId())
                .customerId(event.getCustomerId())
                .items(event.getItems().stream()
                        .map(item -> OrderItemEventDto.builder()
                                .productId(item.getProductId())
                                .productName(item.getProductName())
                                .quantity(item.getQuantity())
                                .unitPrice(item.getUnitPrice().getAmount())
                                .currency(item.getUnitPrice().getCurrency().getCurrencyCode())
                                .build())
                        .collect(Collectors.toList()))
                .totalAmount(event.getTotalAmount().getAmount())
                .currency(event.getTotalAmount().getCurrency().getCurrencyCode())
                .build();

        String key = event.getAggregateId().toString();

        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(KafkaConfiguration.ORDER_EVENTS_TOPIC, key, dto);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish OrderCreatedEvent for order: {}",
                        event.getAggregateId(), ex);
            } else {
                log.info("Published OrderCreatedEvent for order: {} to partition: {}",
                        event.getAggregateId(),
                        result.getRecordMetadata().partition());
            }
        });
    }

    private void publishOrderStatusEvent(OrderConfirmedEvent event) {
        publishStatusEvent(event.getEventId(), event.getEventType(),
                event.getOccurredOn(), event.getAggregateId(),
                event.getCustomerId(), "CONFIRMED");
    }

    private void publishOrderStatusEvent(OrderCancelledEvent event) {
        publishStatusEvent(event.getEventId(), event.getEventType(),
                event.getOccurredOn(), event.getAggregateId(),
                event.getCustomerId(), "CANCELLED");
    }

    private void publishOrderStatusEvent(OrderShippedEvent event) {
        publishStatusEvent(event.getEventId(), event.getEventType(),
                event.getOccurredOn(), event.getAggregateId(),
                event.getCustomerId(), "SHIPPED");
    }

    private void publishOrderStatusEvent(OrderDeliveredEvent event) {
        publishStatusEvent(event.getEventId(), event.getEventType(),
                event.getOccurredOn(), event.getAggregateId(),
                event.getCustomerId(), "DELIVERED");
    }

    private void publishStatusEvent(java.util.UUID eventId, String eventType,
                                     java.time.Instant occurredOn, java.util.UUID orderId,
                                     java.util.UUID customerId, String status) {
        OrderStatusEventDto dto = OrderStatusEventDto.builder()
                .eventId(eventId)
                .eventType(eventType)
                .occurredOn(occurredOn)
                .orderId(orderId)
                .customerId(customerId)
                .status(status)
                .build();

        String key = orderId.toString();

        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(KafkaConfiguration.ORDER_STATUS_EVENTS_TOPIC, key, dto);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish {} for order: {}", eventType, orderId, ex);
            } else {
                log.info("Published {} for order: {} - status: {}",
                        eventType, orderId, status);
            }
        });
    }
}