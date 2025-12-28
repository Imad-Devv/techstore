package com.techstore.order.application.usecase;

import com.techstore.common.application.UseCase;
import com.techstore.common.domain.exception.EntityNotFoundException;
import com.techstore.common.domain.valueobject.Money;
import com.techstore.order.application.dto.CreateOrderRequest;
import com.techstore.order.application.dto.OrderItemRequest;
import com.techstore.order.application.dto.OrderResponse;
import com.techstore.order.application.mapper.OrderMapper;
import com.techstore.order.domain.entity.Order;
import com.techstore.order.domain.entity.OrderItem;
import com.techstore.order.domain.port.OrderRepositoryPort;
import com.techstore.order.domain.port.ProductServicePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Use Case : Créer une commande
 * 
 * Flow:
 * 1. Valider les produits existent
 * 2. Vérifier le stock disponible
 * 3. Créer l'Order avec OrderItems
 * 4. Réserver le stock
 * 5. Sauvegarder (déclenche publication des events)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreateOrderUseCase implements UseCase<CreateOrderRequest, OrderResponse> {

    private final OrderRepositoryPort orderRepository;
    private final ProductServicePort productService;
    private final OrderMapper mapper;

    @Override
    @Transactional
    public OrderResponse execute(CreateOrderRequest request) {
        log.info("Creating order for customer: {}", request.getCustomerId());

        // 1. Préparer les OrderItems en récupérant les infos produits
        List<OrderItem> orderItems = prepareOrderItems(request.getItems());

        // 2. Créer la commande (génère OrderCreatedEvent)
        Order order = new Order(request.getCustomerId(), orderItems);

        // 3. Réserver le stock pour chaque item
        reserveStockForOrder(orderItems);

        // 4. Sauvegarder (publie les events automatiquement)
        Order savedOrder = orderRepository.save(order);

        log.info("Order created successfully: {}", savedOrder.getId());

        return mapper.toResponse(savedOrder);
    }

    private List<OrderItem> prepareOrderItems(List<OrderItemRequest> itemRequests) {
        List<OrderItem> items = new ArrayList<>();

        for (OrderItemRequest itemRequest : itemRequests) {
            // Récupérer les infos produit depuis Product Service
            ProductServicePort.ProductInfo productInfo = 
                productService.getProductInfo(itemRequest.getProductId());

            // Vérifier que le produit existe
            if (productInfo == null) {
                throw new EntityNotFoundException(
                    "Product", itemRequest.getProductId());
            }

            // Créer l'OrderItem
            Money unitPrice = Money.of(productInfo.price(), productInfo.currency());
            OrderItem item = new OrderItem(
                productInfo.id(),
                productInfo.name(),
                itemRequest.getQuantity(),
                unitPrice
            );

            items.add(item);
        }

        return items;
    }

    private void reserveStockForOrder(List<OrderItem> items) {
        for (OrderItem item : items) {
            log.debug("Reserving stock: {} units of product {}",
                item.getQuantity(), item.getProductId());

            productService.reserveStock(item.getProductId(), item.getQuantity());
        }
    }
}