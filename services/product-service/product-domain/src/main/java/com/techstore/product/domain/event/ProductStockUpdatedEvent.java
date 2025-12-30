package com.techstore.product.domain.event;

import com.techstore.common.domain.event.DomainEvent;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Event emitted when product stock is updated
 */
@Getter
public class ProductStockUpdatedEvent implements DomainEvent {
    private final UUID eventId;
    private final Instant occurredOn;
    private final UUID aggregateId;
    private final int oldStock;
    private final int newStock;
    private final String operation;
    private final String name;

    public ProductStockUpdatedEvent(UUID productId, String name, int oldStock, int newStock, String operation) {

        this.eventId = UUID.randomUUID();
        this.occurredOn = Instant.now();
        this.aggregateId = productId;
        this.oldStock = oldStock;
        this.newStock = newStock;
        this.operation = operation;
        this.name = name;
    }

    @Override
    public String getEventType() {
        return "ProductStockUpdated";
    }
}
