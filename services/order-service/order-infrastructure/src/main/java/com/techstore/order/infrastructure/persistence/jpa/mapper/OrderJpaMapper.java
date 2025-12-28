package com.techstore.order.infrastructure.persistence.jpa.mapper;

import com.techstore.common.domain.valueobject.Money;
import com.techstore.order.domain.entity.Order;
import com.techstore.order.domain.entity.OrderItem;
import com.techstore.order.infrastructure.persistence.jpa.entity.OrderJpaEntity;
import com.techstore.order.infrastructure.persistence.jpa.entity.OrderItemJpaEntity;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Mapper between JPA entities and Domain entities.
 * This is crucial in Hexagonal Architecture to keep layers separate.
 */
@Component
public class OrderJpaMapper {

    /**
     * Convert Domain Order to JPA Entity
     */
    public OrderJpaEntity toJpaEntity(Order order) {
        OrderJpaEntity jpaEntity = OrderJpaEntity.builder()
                .id(order.getId())
                .customerId(order.getCustomerId())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount().getAmount())
                .currency(order.getTotalAmount().getCurrency().getCurrencyCode())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                // IMPORTANT: Ne pas set version pour permettre à JPA de détecter si c'est nouveau
                .version(order.isNew() ? null : order.getVersion())
                .build();

        // Map items
        order.getItems().forEach(item -> {
            OrderItemJpaEntity itemJpa = toJpaEntity(item);
            jpaEntity.addItem(itemJpa); // Maintains bidirectional relationship
        });

        return jpaEntity;
    }

    /**
     * Convert JPA Entity to Domain Order
     */
    public Order toDomain(OrderJpaEntity jpaEntity) {
        Money totalAmount = Money.of(jpaEntity.getTotalAmount(), jpaEntity.getCurrency());

        var items = jpaEntity.getItems().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());

        // Use reconstruction constructor (no events)
        return new Order(
                jpaEntity.getId(),
                jpaEntity.getCustomerId(),
                jpaEntity.getStatus(),
                totalAmount,
                items
        );
    }

    /**
     * Convert Domain OrderItem to JPA Entity
     */
    private OrderItemJpaEntity toJpaEntity(OrderItem item) {
        return OrderItemJpaEntity.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice().getAmount())
                .currency(item.getUnitPrice().getCurrency().getCurrencyCode())
                .subtotal(item.getSubtotal().getAmount())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                // IMPORTANT: Ne pas set version pour permettre à JPA de détecter si c'est nouveau
                .version(item.isNew() ? null : item.getVersion())
                .build();
    }

    /**
     * Convert JPA Entity to Domain OrderItem
     */
    private OrderItem toDomain(OrderItemJpaEntity jpaEntity) {
        Money unitPrice = Money.of(jpaEntity.getUnitPrice(), jpaEntity.getCurrency());
        Money subtotal = Money.of(jpaEntity.getSubtotal(), jpaEntity.getCurrency());

        // Use reconstruction constructor
        return new OrderItem(
                jpaEntity.getId(),
                jpaEntity.getProductId(),
                jpaEntity.getProductName(),
                jpaEntity.getQuantity(),
                unitPrice,
                subtotal
        );
    }
}