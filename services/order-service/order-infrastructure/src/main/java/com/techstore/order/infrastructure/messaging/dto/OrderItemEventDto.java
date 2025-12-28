package com.techstore.order.infrastructure.messaging.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemEventDto {
    private UUID productId;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
    private String currency;
}