package com.techstore.order.domain.entity;

import com.techstore.common.domain.BaseEntity;
import com.techstore.common.domain.valueobject.Money;

import java.util.UUID;

/**
 * OrderItem entity - Part of the Order aggregate.
 * Represents a single item in an order.
 */
public class OrderItem extends BaseEntity {
    
    private UUID productId;
    private String productName;  // Denormalized for display
    private int quantity;
    private Money unitPrice;
    private Money subtotal;

    // Constructor pour création
    public OrderItem(UUID productId, String productName, int quantity, Money unitPrice) {
        super();
        validateCreation(productId, productName, quantity, unitPrice);
        
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = unitPrice.multiply(quantity);
    }

    // Constructor pour reconstruction (depuis DB)
    public OrderItem(UUID id, UUID productId, String productName, 
                     int quantity, Money unitPrice, Money subtotal) {
        super(id);
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }

    // Getters
    public UUID getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    public Money getSubtotal() {
        return subtotal;
    }

    // Validation
    public void validate() {
        validateCreation(this.productId, this.productName, this.quantity, this.unitPrice);
    }

    private void validateCreation(UUID productId, String productName, int quantity, Money unitPrice) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (unitPrice == null || !unitPrice.isPositive()) {
            throw new IllegalArgumentException("Unit price must be positive");
        }
    }
}