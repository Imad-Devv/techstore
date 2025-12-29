package com.techstore.billing.domain.event;

import com.techstore.common.domain.event.DomainEvent;
import com.techstore.common.domain.valueobject.Money;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Event emitted when an invoice is created
 */
@Getter
public class InvoiceCreatedEvent implements DomainEvent {
    
    private final UUID eventId;
    private final Instant occurredOn;
    private final UUID aggregateId;      // Invoice ID
    private final String invoiceNumber;
    private final UUID orderId;
    private final UUID customerId;
    private final Money totalWithTax;

    public InvoiceCreatedEvent(UUID invoiceId, String invoiceNumber,
                               UUID orderId, UUID customerId, Money totalWithTax) {
        this.eventId = UUID.randomUUID();
        this.occurredOn = Instant.now();
        this.aggregateId = invoiceId;
        this.invoiceNumber = invoiceNumber;
        this.orderId = orderId;
        this.customerId = customerId;
        this.totalWithTax = totalWithTax;
    }

    @Override
    public String getEventType() {
        return "InvoiceCreated";
    }
}