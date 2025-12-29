package com.techstore.billing.application.dto;

import com.techstore.billing.domain.entity.InvoiceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceResponse {
    private UUID id;
    private String invoiceNumber;
    private UUID orderId;
    private UUID customerId;
    private LocalDate invoiceDate;
    private LocalDate dueDate;
    private BigDecimal totalAmount;
    private BigDecimal taxAmount;
    private BigDecimal totalWithTax;
    private String currency;
    private InvoiceStatus status;
    private List<InvoiceItemResponse> items;
    private Instant createdAt;
    private Instant updatedAt;
}