package com.techstore.product.domain.event;

import com.techstore.common.domain.event.DomainEvent;
import com.techstore.common.domain.valueobject.Money;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Event emitted when a product is created
 */
@Getter
public class ProductCreatedEvent implements DomainEvent {
    private final UUID eventId;
    private final Instant occurredOn;
    private final UUID aggregateId;
    private final String productName;
    private final Money price;
    private final int initialStock;
    private final UUID categoryId;

    public ProductCreatedEvent(UUID productId, String productName, Money price, int initialStock, UUID categoryId) {
        this.eventId = UUID.randomUUID();
        this.occurredOn = Instant.now();
        this.aggregateId = productId;
        this.productName = productName;
        this.price = price;
        this.initialStock = initialStock;
        this.categoryId = categoryId;
    }

    @Override
    public String getEventType() {
        return "ProductCreated";
    }
}
