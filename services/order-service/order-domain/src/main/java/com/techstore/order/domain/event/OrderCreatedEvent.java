package com.techstore.order.domain.event;

import com.techstore.common.domain.event.DomainEvent;
import com.techstore.common.domain.valueobject.Money;
import com.techstore.order.domain.entity.OrderItem;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Event emitted when an order is created
 */
@Getter
public class OrderCreatedEvent implements DomainEvent {
    private final UUID eventId;
    private final Instant occurredOn;
    private final UUID aggregateId;  // Order ID
    private final UUID customerId;
    private final List<OrderItem> items;
    private final Money totalAmount;

    public OrderCreatedEvent(UUID orderId, UUID customerId, List<OrderItem> items, Money totalAmount) {
        this.eventId = UUID.randomUUID();
        this.occurredOn = Instant.now();
        this.aggregateId = orderId;
        this.customerId = customerId;
        this.items = items;
        this.totalAmount = totalAmount;
    }

    @Override
    public String getEventType() {
        return "OrderCreated";
    }

}
