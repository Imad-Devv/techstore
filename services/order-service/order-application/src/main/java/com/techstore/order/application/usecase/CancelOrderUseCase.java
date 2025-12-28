package com.techstore.order.application.usecase;

import com.techstore.common.application.UseCase;
import com.techstore.common.domain.exception.EntityNotFoundException;
import com.techstore.order.application.dto.OrderResponse;
import com.techstore.order.application.mapper.OrderMapper;
import com.techstore.order.domain.entity.Order;
import com.techstore.order.domain.port.OrderRepositoryPort;
import com.techstore.order.domain.port.ProductServicePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Use Case : Annuler une commande
 * 
 * Flow:
 * 1. Récupérer la commande
 * 2. Libérer le stock des produits
 * 3. Annuler la commande (génère OrderCancelledEvent)
 * 4. Sauvegarder (publie l'event)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CancelOrderUseCase implements UseCase<UUID, OrderResponse> {

    private final OrderRepositoryPort orderRepository;
    private final ProductServicePort productService;
    private final OrderMapper mapper;

    @Override
    @Transactional
    public OrderResponse execute(UUID orderId) {
        log.info("Cancelling order: {}", orderId);

        // 1. Récupérer la commande
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order", orderId));

        // 2. Libérer le stock (avant l'annulation pour éviter les problèmes)
        order.getItems().forEach(item -> {
            log.debug("Releasing stock: {} units of product {}",
                    item.getQuantity(), item.getProductId());
            productService.releaseStock(item.getProductId(), item.getQuantity());
        });

        // 3. Annuler (déclenche la logique métier + génère l'event)
        order.cancel();

        // 4. Sauvegarder (publie OrderCancelledEvent)
        Order cancelledOrder = orderRepository.save(order);

        log.info("Order cancelled successfully: {}", orderId);

        return mapper.toResponse(cancelledOrder);
    }
}