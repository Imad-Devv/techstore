package com.techstore.order.infrastructure.messaging.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO for Order Status Events (Confirmed, Cancelled, Shipped, Delivered)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusEventDto {
    private UUID eventId;
    private String eventType;
    private Instant occurredOn;
    private UUID orderId;
    private UUID customerId;
    private String status;
}