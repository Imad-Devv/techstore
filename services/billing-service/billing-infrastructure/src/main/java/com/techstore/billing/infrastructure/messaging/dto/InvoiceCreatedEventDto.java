package com.techstore.billing.infrastructure.messaging.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceCreatedEventDto {
    private UUID eventId;
    private String eventType;
    private Instant occurredOn;
    private UUID invoiceId;
    private String invoiceNumber;
    private UUID orderId;
    private UUID customerId;
    private BigDecimal totalWithTax;
    private String currency;
}