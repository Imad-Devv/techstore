package com.techstore.order.infrastructure.messaging.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * DTO for OrderCreatedEvent - sent to Kafka
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEventDto {
    private UUID eventId;
    private String eventType;
    private Instant occurredOn;
    private UUID orderId;
    private UUID customerId;
    private List<OrderItemEventDto> items;
    private BigDecimal totalAmount;
    private String currency;
}