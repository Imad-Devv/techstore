package com.techstore.order.infrastructure.rest.controller;

import com.techstore.order.application.dto.CreateOrderRequest;
import com.techstore.order.application.dto.OrderResponse;
import com.techstore.order.application.usecase.*;
import com.techstore.order.domain.entity.OrderStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Order operations
 */
@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final ConfirmOrderUseCase confirmOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final ShipOrderUseCase shipOrderUseCase;
    private final DeliverOrderUseCase deliverOrderUseCase;
    private final GetOrderByIdUseCase getOrderByIdUseCase;
    private final GetAllOrdersUseCase getAllOrdersUseCase;
    private final GetOrdersByCustomerUseCase getOrdersByCustomerUseCase;
    private final GetOrdersByStatusUseCase getOrdersByStatusUseCase;

    /**
     * Create a new order
     * POST /api/orders
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        
        log.info("Creating order for customer: {}", request.getCustomerId());
        
        OrderResponse response = createOrderUseCase.execute(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get order by ID
     * GET /api/orders/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable UUID id) {
        log.debug("Getting order: {}", id);
        
        OrderResponse response = getOrderByIdUseCase.execute(id);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get all orders
     * GET /api/orders
     */
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders(
            @RequestParam(required = false) String status) {

        log.info("Getting orders with status filter: {}", status);

        if (status != null && !status.isBlank()) {
            try {
                OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
                List<OrderResponse> orders = getOrdersByStatusUseCase.execute(orderStatus);
                return ResponseEntity.ok(orders);
            } catch (IllegalArgumentException e) {
                log.error("Invalid status: {}", status);
                return ResponseEntity.badRequest().build();
            }
        }

        // Pas de filtre : retourner toutes les commandes
        List<OrderResponse> response = getAllOrdersUseCase.execute(null);
        return ResponseEntity.ok(response);
    }

    /**
     * Get orders by customer
     * GET /api/orders/customer/{customerId}
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByCustomer(
            @PathVariable UUID customerId) {
        
        log.debug("Getting orders for customer: {}", customerId);
        
        List<OrderResponse> response = getOrdersByCustomerUseCase.execute(customerId);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Confirm an order
     * PUT /api/orders/{id}/confirm
     */
    @PutMapping("/{id}/confirm")
    public ResponseEntity<OrderResponse> confirmOrder(@PathVariable UUID id) {
        log.info("Confirming order: {}", id);
        
        OrderResponse response = confirmOrderUseCase.execute(id);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Cancel an order
     * PUT /api/orders/{id}/cancel
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable UUID id) {
        log.info("Cancelling order: {}", id);
        
        OrderResponse response = cancelOrderUseCase.execute(id);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Ship an order
     * PUT /api/orders/{id}/ship
     */
    @PutMapping("/{id}/ship")
    public ResponseEntity<OrderResponse> shipOrder(@PathVariable UUID id) {
        log.info("Shipping order: {}", id);
        
        OrderResponse response = shipOrderUseCase.execute(id);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Deliver an order
     * PUT /api/orders/{id}/deliver
     */
    @PutMapping("/{id}/deliver")
    public ResponseEntity<OrderResponse> deliverOrder(@PathVariable UUID id) {
        log.info("Delivering order: {}", id);
        
        OrderResponse response = deliverOrderUseCase.execute(id);
        
        return ResponseEntity.ok(response);
    }

}