package com.techstore.order.domain.event;

import com.techstore.common.domain.event.DomainEvent;
import com.techstore.order.domain.entity.OrderItem;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Event emitted when an order is cancelled
 */
@Getter
public class OrderCancelledEvent implements DomainEvent {
    private final UUID eventId;
    private final Instant occurredOn;
    private final UUID aggregateId;  // Order ID
    private final UUID customerId;
    private final List<OrderItem> items;  // Pour restaurer le stock

    public OrderCancelledEvent(UUID orderId, UUID customerId, List<OrderItem> items) {
        this.eventId = UUID.randomUUID();
        this.occurredOn = Instant.now();
        this.aggregateId = orderId;
        this.customerId = customerId;
        this.items = items;
    }

    @Override
    public String getEventType() {
        return "OrderCancelled";
    }
}