package com.techstore.order.infrastructure.persistence.jpa.repository;

import com.techstore.order.domain.entity.OrderStatus;
import com.techstore.order.infrastructure.persistence.jpa.entity.OrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA Repository for Order persistence.
 */
@Repository
public interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, UUID> {

    /**
     * Find orders by customer ID
     */
    List<OrderJpaEntity> findByCustomerId(UUID customerId);

    /**
     * Find orders by status
     */
    List<OrderJpaEntity> findByStatus(OrderStatus status);

    /**
     * Find orders by customer and status
     */
    List<OrderJpaEntity> findByCustomerIdAndStatus(UUID customerId, OrderStatus status);

    /**
     * Check if order exists for customer
     */
    boolean existsByCustomerId(UUID customerId);

    /**
     * Count orders by status
     */
    long countByStatus(OrderStatus status);

    /**
     * Find orders with items (fetch join to avoid N+1)
     */
    @Query("SELECT DISTINCT o FROM OrderJpaEntity o LEFT JOIN FETCH o.items WHERE o.id = :orderId")
    OrderJpaEntity findByIdWithItems(@Param("orderId") UUID orderId);
}