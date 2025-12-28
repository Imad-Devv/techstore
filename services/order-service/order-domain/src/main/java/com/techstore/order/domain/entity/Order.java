package com.techstore.order.domain.entity;

import com.techstore.common.domain.BaseEntity;
import com.techstore.common.domain.exception.BusinessRuleViolationException;
import com.techstore.common.domain.valueobject.Money;
import com.techstore.order.domain.event.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Order aggregate root.
 * An order contains multiple order items and manages its lifecycle.
 */
public class Order extends BaseEntity {
    
    private UUID customerId;
    private OrderStatus status;
    private Money totalAmount;
    private List<OrderItem> items;
    private final List<Object> domainEvents = new ArrayList<>();

    // Constructor pour création
    public Order(UUID customerId, List<OrderItem> items) {
        super();
        validateCreation(customerId, items);
        
        this.customerId = customerId;
        this.items = new ArrayList<>(items);
        this.status = OrderStatus.PENDING;
        this.totalAmount = calculateTotalAmount();
        
        // Register event
        registerEvent(new OrderCreatedEvent(this.id, this.customerId, this.items, this.totalAmount));
    }

    // Constructor pour reconstruction (depuis DB)
    public Order(UUID id, UUID customerId, OrderStatus status, Money totalAmount, List<OrderItem> items) {
        super(id);
        this.customerId = customerId;
        this.status = status;
        this.totalAmount = totalAmount;
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
    }

    // Getters
    public UUID getCustomerId() {
        return customerId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Money getTotalAmount() {
        return totalAmount;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    // Business methods
    public void confirm() {
        if (status != OrderStatus.PENDING) {
            throw new BusinessRuleViolationException(
                "Only PENDING orders can be confirmed. Current status: " + status);
        }
        
        this.status = OrderStatus.CONFIRMED;
        markAsUpdated();
        
        registerEvent(new OrderConfirmedEvent(this.id, this.customerId));
    }

    public void cancel() {
        if (status == OrderStatus.DELIVERED || status == OrderStatus.CANCELLED) {
            throw new BusinessRuleViolationException(
                "Cannot cancel order with status: " + status);
        }
        
        this.status = OrderStatus.CANCELLED;
        markAsUpdated();
        
        registerEvent(new OrderCancelledEvent(this.id, this.customerId, this.items));
    }

    public void markAsShipped() {
        if (status != OrderStatus.CONFIRMED) {
            throw new BusinessRuleViolationException(
                "Only CONFIRMED orders can be shipped. Current status: " + status);
        }
        
        this.status = OrderStatus.SHIPPED;
        markAsUpdated();

        registerEvent(new OrderShippedEvent(this.id, this.customerId));
    }

    public void markAsDelivered() {
        if (status != OrderStatus.SHIPPED) {
            throw new BusinessRuleViolationException(
                "Only SHIPPED orders can be delivered. Current status: " + status);
        }
        
        this.status = OrderStatus.DELIVERED;
        markAsUpdated();

        registerEvent(new OrderDeliveredEvent(this.id, this.customerId));
    }

    public boolean canBeCancelled() {
        return status != OrderStatus.DELIVERED && status != OrderStatus.CANCELLED;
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

    // Private helpers
    private Money calculateTotalAmount() {
        return items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(Money.euro(0), Money::add);
    }

    private void validateCreation(UUID customerId, List<OrderItem> items) {
        if (customerId == null) {
            throw new IllegalArgumentException("Customer ID cannot be null");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must have at least one item");
        }
        
        // Validate each item
        items.forEach(OrderItem::validate);
    }
}