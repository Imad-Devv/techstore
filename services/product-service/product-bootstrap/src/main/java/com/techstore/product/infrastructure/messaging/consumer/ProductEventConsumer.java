package com.techstore.product.infrastructure.messaging.consumer;

import com.techstore.product.infrastructure.messaging.dto.ProductCreatedEventDto;
import com.techstore.product.infrastructure.messaging.dto.ProductStockUpdatedEventDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Test consumer to verify events are being published correctly.
 * In a real system, this would be in a different microservice.
 */
@Slf4j
@Component
public class ProductEventConsumer {
    
    @KafkaListener(
        topics = "product-events",
        groupId = "product-service-test-group",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeProductEvent(
            @Payload ProductCreatedEventDto event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        
        log.info("=== Received ProductCreatedEvent ===");
        log.info("Event ID: {}", event.getEventId());
        log.info("Product ID: {}", event.getProductId());
        log.info("Product Name: {}", event.getProductName());
        log.info("Price: {} {}", event.getPrice(), event.getCurrency());
        log.info("Initial Stock: {}", event.getInitialStock());
        log.info("Partition: {}, Offset: {}", partition, offset);
        log.info("===================================");
    }
    
    @KafkaListener(
        topics = "product-stock-events",
        groupId = "product-service-test-group",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeStockEvent(
            @Payload ProductStockUpdatedEventDto event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        
        log.info("=== Received ProductStockUpdatedEvent ===");
        log.info("Event ID: {}", event.getEventId());
        log.info("Product ID: {}", event.getProductId());
        log.info("Operation: {}", event.getOperation());
        log.info("Stock: {} -> {}", event.getOldStock(), event.getNewStock());
        log.info("Partition: {}, Offset: {}", partition, offset);
        log.info("========================================");
    }
}