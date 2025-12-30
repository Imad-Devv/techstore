package com.techstore.product.domain.entity;

import com.techstore.common.domain.BaseEntity;
import com.techstore.common.domain.exception.BusinessRuleViolationException;
import com.techstore.common.domain.exception.InsufficientStockException;
import com.techstore.common.domain.valueobject.Money;
import com.techstore.product.domain.event.ProductCreatedEvent;
import com.techstore.product.domain.event.ProductStockUpdatedEvent;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Product aggregate root.
 * Manages product lifecycle and business rules.
 */
@Getter
public class Product extends BaseEntity {

    private String name;
    private String description;
    private Money price;
    private int stock;
    private UUID categoryId;
    private ProductStatus status;

    // Domain events (will be published by infrastructure)
    private final List<Object> domainEvents = new ArrayList<>();

    // Constructor pour création
    public Product(String name, String description, Money price, int stock, UUID categoryId) {
        super();
        validateCreation(name, price, stock);

        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.categoryId = categoryId;
        this.status = ProductStatus.ACTIVE;

        // Register domain event
        registerEvent(new ProductCreatedEvent(this.id, this.name, this.price, this.stock, this.categoryId));
    }

    // Constructor pour reconstruction (depuis DB)
    public Product(UUID id, String name, String description, Money price,
                   int stock, UUID categoryId, ProductStatus status) {
        super(id);
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.categoryId = categoryId;
        this.status = status;
    }

    // Business methods
    public void updateName(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }
        this.name = newName;
        markAsUpdated();
    }

    public void updateDescription(String newDescription) {
        this.description = newDescription;
        markAsUpdated();
    }

    public void updatePrice(Money newPrice) {
        if (newPrice == null || !newPrice.isPositive()) {
            throw new IllegalArgumentException("Product price must be positive");
        }
        this.price = newPrice;
        markAsUpdated();
    }

    public void decrementStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        if (this.stock < quantity) {
            throw new InsufficientStockException(this.name, quantity, this.stock);
        }

        int oldStock = this.stock;
        this.stock -= quantity;
        markAsUpdated();

        registerEvent(new ProductStockUpdatedEvent(this.id, this.name, oldStock, this.stock, "DECREMENT"));
    }

    public void incrementStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        int oldStock = this.stock;
        this.stock += quantity;
        markAsUpdated();

        registerEvent(new ProductStockUpdatedEvent(this.id, this.name, oldStock, this.stock, "INCREMENT"));
    }

    public void activate() {
        if (this.status == ProductStatus.ACTIVE) {
            throw new BusinessRuleViolationException("Product is already active");
        }
        this.status = ProductStatus.ACTIVE;
        markAsUpdated();
    }

    public void deactivate() {
        if (this.status == ProductStatus.INACTIVE) {
            throw new BusinessRuleViolationException("Product is already inactive");
        }
        this.status = ProductStatus.INACTIVE;
        markAsUpdated();
    }

    public void discontinue() {
        this.status = ProductStatus.DISCONTINUED;
        markAsUpdated();
    }

    public boolean isAvailable() {
        return this.status == ProductStatus.ACTIVE && this.stock > 0;
    }

    public boolean hasLowStock(int threshold) {
        return this.stock <= threshold;
    }

    // Domain events management
    private void registerEvent(Object event) {
        this.domainEvents.add(event);
    }

    public List<Object> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public void clearDomainEvents() {
        this.domainEvents.clear();
    }

    // Validation
    private void validateCreation(String name, Money price, int stock) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }
        if (name.length() > 200) {
            throw new IllegalArgumentException("Product name cannot exceed 200 characters");
        }
        if (price == null || !price.isPositive()) {
            throw new IllegalArgumentException("Product price must be positive");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Product stock cannot be negative");
        }
    }
}