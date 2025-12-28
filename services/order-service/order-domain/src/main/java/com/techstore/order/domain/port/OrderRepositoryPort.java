package com.techstore.order.domain.port;

import com.techstore.order.domain.entity.Order;
import com.techstore.order.domain.entity.OrderStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port for Order persistence.
 * Implemented by infrastructure layer.
 */
public interface OrderRepositoryPort {
    
    Order save(Order order);
    
    Optional<Order> findById(UUID id);
    
    List<Order> findAll();
    
    List<Order> findByCustomerId(UUID customerId);

    List<Order> findByStatus(OrderStatus status);

    void deleteById(UUID id);
    
    boolean existsById(UUID id);

}