package com.techstore.billing.infrastructure.rest.client;

import com.techstore.billing.domain.port.OrderServicePort;
import com.techstore.billing.infrastructure.rest.dto.OrderResponseDto;
import com.techstore.common.domain.exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * REST Client implementation for communicating with Order Service
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderServiceRestClient implements OrderServicePort {

    private final WebClient.Builder webClientBuilder;

    @Value("${app.order-service.url:http://order-service}")
    private String orderServiceUrl;

    @Value("${app.order-service.timeout:5}")
    private int timeoutSeconds;

    /**
     * Récupère les commandes DELIVERED sans facture
     */
    @Override
    public List<OrderInfo> getDeliveredOrdersWithoutInvoice() {
        log.debug("Fetching delivered orders without invoice from Order Service");

        try {
            // Appel à Order Service pour récupérer les commandes DELIVERED
            List<OrderResponseDto> orders = webClientBuilder.build()
                    .get()
                    .uri(orderServiceUrl + "/api/orders?status=DELIVERED")
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<OrderResponseDto>>() {})
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .block();

            if (orders == null || orders.isEmpty()) {
                log.debug("No delivered orders found");
                return List.of();
            }

            log.debug("Found {} delivered orders", orders.size());

            return orders.stream()
                    .map(this::toOrderInfo)
                    .collect(Collectors.toList());

        } catch (WebClientResponseException e) {
            log.error("Error fetching delivered orders: Status={}, Body={}", 
                    e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to fetch delivered orders", e);
        } catch (Exception e) {
            log.error("Unexpected error fetching delivered orders", e);
            throw new RuntimeException("Failed to fetch delivered orders", e);
        }
    }

    /**
     * Récupère une commande par son ID
     */
    @Override
    public OrderInfo getOrderById(UUID orderId) {
        log.debug("Fetching order {} from Order Service", orderId);

        try {
            OrderResponseDto order = webClientBuilder.build()
                    .get()
                    .uri(orderServiceUrl + "/api/orders/{id}", orderId)
                    .retrieve()
                    .bodyToMono(OrderResponseDto.class)
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .block();

            if (order == null) {
                throw new EntityNotFoundException("Order", orderId);
            }

            log.debug("Order fetched successfully: {}", orderId);

            return toOrderInfo(order);

        } catch (WebClientResponseException.NotFound e) {
            log.error("Order not found: {}", orderId);
            throw new EntityNotFoundException("Order", orderId);
        } catch (Exception e) {
            log.error("Error fetching order: {}", orderId, e);
            throw new RuntimeException("Failed to fetch order: " + e.getMessage(), e);
        }
    }

    /**
     * Convertit OrderResponseDto vers OrderInfo
     */
    private OrderInfo toOrderInfo(OrderResponseDto dto) {
        List<OrderItemInfo> items = dto.getItems().stream()
                .map(item -> new OrderItemInfo(
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPrice().doubleValue(),
                        item.getCurrency()
                ))
                .collect(Collectors.toList());

        return new OrderInfo(
                dto.getId(),
                dto.getCustomerId(),
                items,
                dto.getTotalAmount().doubleValue(),
                dto.getCurrency()
        );
    }
}