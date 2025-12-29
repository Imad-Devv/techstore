package com.techstore.billing.domain.entity;

import com.techstore.common.domain.BaseEntity;
import com.techstore.common.domain.valueobject.Money;
import lombok.Getter;

import java.util.UUID;

/**
 * InvoiceItem entity - Part of Invoice aggregate.
 * Represents a single line item in an invoice.
 */
@Getter
public class InvoiceItem extends BaseEntity {

    private UUID productId;
    private String productName;
    private int quantity;
    private Money unitPrice;
    private Money subtotal;

    // Constructor pour création
    public InvoiceItem(UUID productId, String productName, int quantity, Money unitPrice) {
        super();
        validateCreation(productId, productName, quantity, unitPrice);

        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = unitPrice.multiply(quantity);
    }

    // Constructor pour reconstruction (depuis DB)
    public InvoiceItem(UUID id, UUID productId, String productName,
                       int quantity, Money unitPrice, Money subtotal) {
        super(id);
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }

    // Validation
    private void validateCreation(UUID productId, String productName, 
                                   int quantity, Money unitPrice) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be blank");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (unitPrice == null || !unitPrice.isPositive()) {
            throw new IllegalArgumentException("Unit price must be positive");
        }
    }
}