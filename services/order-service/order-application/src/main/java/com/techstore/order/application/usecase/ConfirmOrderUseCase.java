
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
 * Use Case : Confirmer une commande
 * 
 * Flow:
 * 1. Récupérer la commande
 * 2. Appeler confirm() (génère OrderConfirmedEvent)
 * 3. Sauvegarder (publie l'event)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConfirmOrderUseCase implements UseCase<UUID, OrderResponse> {

    private final OrderRepositoryPort orderRepository;
    private final OrderMapper mapper;

    @Override
    @Transactional
    public OrderResponse execute(UUID orderId) {
        log.info("Confirming order: {}", orderId);

        // 1. Récupérer la commande
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order", orderId));

        // 2. Confirmer (déclenche la logique métier + génère l'event)
        order.confirm();

        // 3. Sauvegarder (publie OrderConfirmedEvent)
        Order confirmedOrder = orderRepository.save(order);

        log.info("Order confirmed successfully: {}", orderId);

        return mapper.toResponse(confirmedOrder);
    }
}