// order-domain/event/OrderDeliveredEvent.java
package com.techstore.order.domain.event;

import com.techstore.common.domain.event.DomainEvent;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
public class OrderDeliveredEvent implements DomainEvent {
    private final UUID eventId;
    private final Instant occurredOn;
    private final UUID aggregateId;
    private final UUID customerId;

    public OrderDeliveredEvent(UUID orderId, UUID customerId) {
        this.eventId = UUID.randomUUID();
        this.occurredOn = Instant.now();
        this.aggregateId = orderId;
        this.customerId = customerId;
    }

    @Override
    public String getEventType() {
        return "OrderDelivered";
    }
}