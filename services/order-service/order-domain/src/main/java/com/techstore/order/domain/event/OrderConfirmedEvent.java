package com.techstore.order.domain.event;

import com.techstore.common.domain.event.DomainEvent;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Event emitted when an order is confirmed
 */
@Getter
public class OrderConfirmedEvent implements DomainEvent {
    private final UUID eventId;
    private final Instant occurredOn;
    private final UUID aggregateId;  // Order ID
    private final UUID customerId;

    public OrderConfirmedEvent(UUID orderId, UUID customerId) {
        this.eventId = UUID.randomUUID();
        this.occurredOn = Instant.now();
        this.aggregateId = orderId;
        this.customerId = customerId;
    }

    @Override
    public String getEventType() {
        return "OrderConfirmed";
    }
}
