package com.techstore.order.application.usecase;

import com.techstore.common.application.UseCase;
import com.techstore.common.domain.exception.EntityNotFoundException;
import com.techstore.order.application.dto.OrderResponse;
import com.techstore.order.application.mapper.OrderMapper;
import com.techstore.order.domain.entity.Order;
import com.techstore.order.domain.port.OrderRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Use Case : Marquer une commande comme livrée
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeliverOrderUseCase implements UseCase<UUID, OrderResponse> {

    private final OrderRepositoryPort orderRepository;
    private final OrderMapper mapper;

    @Override
    @Transactional
    public OrderResponse execute(UUID orderId) {
        log.info("Delivering order: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order", orderId));

        order.markAsDelivered();

        Order deliveredOrder = orderRepository.save(order);

        log.info("Order delivered successfully: {}", orderId);

        return mapper.toResponse(deliveredOrder);
    }
}