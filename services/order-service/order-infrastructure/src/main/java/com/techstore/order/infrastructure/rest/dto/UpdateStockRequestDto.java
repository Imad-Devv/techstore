package com.techstore.order.infrastructure.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour envoyer une requête de mise à jour du stock à Product Service
 * Correspond à UpdateStockRequest de Product Service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStockRequestDto {
    private Integer quantity;
    private String operation;  // "INCREMENT" ou "DECREMENT"
}