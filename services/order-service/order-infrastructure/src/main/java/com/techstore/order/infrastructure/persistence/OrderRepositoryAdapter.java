package com.techstore.order.infrastructure.persistence;

import com.techstore.order.domain.entity.Order;
import com.techstore.order.domain.entity.OrderStatus;
import com.techstore.order.domain.port.OrderRepositoryPort;
import com.techstore.order.domain.port.EventPublisherPort;
import com.techstore.order.infrastructure.persistence.jpa.entity.OrderJpaEntity;
import com.techstore.order.infrastructure.persistence.jpa.mapper.OrderJpaMapper;
import com.techstore.order.infrastructure.persistence.jpa.repository.OrderJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Adapter implementing OrderRepositoryPort using JPA.
 * This is the Hexagonal Architecture "output adapter".
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepositoryPort {

    private final OrderJpaRepository jpaRepository;
    private final OrderJpaMapper mapper;
    private final EventPublisherPort eventPublisher;

    @Override
    public Order save(Order order) {
        log.debug("Saving order: {}", order.getId());

        // 1. Convert to JPA entity
        OrderJpaEntity jpaEntity = mapper.toJpaEntity(order);

        // 2. Save to database
        OrderJpaEntity saved = jpaRepository.save(jpaEntity);

        // 3. Publish domain events
        order.getDomainEvents().forEach(event -> {
            log.debug("Publishing domain event: {}", event.getClass().getSimpleName());
            eventPublisher.publish(event);
        });
        order.clearDomainEvents();

        // 4. Return domain entity
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Order> findById(UUID id) {
        log.debug("Finding order by id: {}", id);
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Order> findAll() {
        log.debug("Finding all orders");
        return jpaRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Order> findByCustomerId(UUID customerId) {
        log.debug("Finding orders by customer: {}", customerId);
        return jpaRepository.findByCustomerId(customerId)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        log.debug("Finding orders by status: {}", status);
        return jpaRepository.findByStatus(status)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(UUID id) {
        log.debug("Deleting order: {}", id);
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }
}