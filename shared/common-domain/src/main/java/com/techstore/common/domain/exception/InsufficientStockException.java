package com.techstore.common.domain.exception;

/**
 * Thrown when there is insufficient stock for a product
 */
public class InsufficientStockException extends DomainException {
    public InsufficientStockException(String productName, int requested, int available) {
        super(String.format("Insufficient stock for product '%s'. Requested: %d, Available: %d",
                productName, requested, available));
    }
}
