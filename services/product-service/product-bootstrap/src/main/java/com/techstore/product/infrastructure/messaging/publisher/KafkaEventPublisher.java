package com.techstore.product.infrastructure.messaging.publisher;

import com.techstore.product.config.KafkaConfiguration;
import com.techstore.product.domain.port.EventPublisherPort;
import com.techstore.product.domain.event.ProductCreatedEvent;
import com.techstore.product.domain.event.ProductStockUpdatedEvent;
import com.techstore.product.infrastructure.messaging.dto.ProductCreatedEventDto;
import com.techstore.product.infrastructure.messaging.dto.ProductStockUpdatedEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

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
        if (event instanceof ProductCreatedEvent productCreatedEvent) {
            publishProductCreatedEvent(productCreatedEvent);
        } else if (event instanceof ProductStockUpdatedEvent stockUpdatedEvent) {
            publishProductStockUpdatedEvent(stockUpdatedEvent);
        } else {
            log.warn("Unknown event type: {}", event.getClass().getName());
        }
    }

    private void publishProductCreatedEvent(ProductCreatedEvent event) {
        ProductCreatedEventDto dto = ProductCreatedEventDto.builder()
                .eventId(event.getEventId())
                .eventType(event.getEventType())
                .occurredOn(event.getOccurredOn())
                .productId(event.getAggregateId())
                .productName(event.getProductName())
                .price(event.getPrice().getAmount())
                .currency(event.getPrice().getCurrency().getCurrencyCode())
                .initialStock(event.getInitialStock())
                .categoryId(event.getCategoryId())
                .build();

        String key = event.getAggregateId().toString();
        
        CompletableFuture<SendResult<String, Object>> future = 
            kafkaTemplate.send(KafkaConfiguration.PRODUCT_EVENTS_TOPIC, key, dto);
        
        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish ProductCreatedEvent for product: {}", 
                    event.getAggregateId(), ex);
            } else {
                log.info("Published ProductCreatedEvent for product: {} to partition: {}", 
                    event.getAggregateId(), 
                    result.getRecordMetadata().partition());
            }
        });
    }

    private void publishProductStockUpdatedEvent(ProductStockUpdatedEvent event) {
        ProductStockUpdatedEventDto dto = ProductStockUpdatedEventDto.builder()
                .eventId(event.getEventId())
                .eventType(event.getEventType())
                .occurredOn(event.getOccurredOn())
                .productId(event.getAggregateId())
                .productName(event.getName())
                .oldStock(event.getOldStock())
                .newStock(event.getNewStock())
                .operation(event.getOperation())
                .build();

        String key = event.getAggregateId().toString();
        
        CompletableFuture<SendResult<String, Object>> future = 
            kafkaTemplate.send(KafkaConfiguration.PRODUCT_STOCK_EVENTS_TOPIC, key, dto);
        
        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish ProductStockUpdatedEvent for product: {}", 
                    event.getAggregateId(), ex);
            } else {
                log.info("Published ProductStockUpdatedEvent for product: {} - {} stock from {} to {}", 
                    event.getAggregateId(), 
                    event.getOperation(),
                    event.getOldStock(),
                    event.getNewStock());
            }
        });
    }
}