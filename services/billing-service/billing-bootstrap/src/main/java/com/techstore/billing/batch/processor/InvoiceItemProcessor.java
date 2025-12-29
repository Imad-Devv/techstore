package com.techstore.billing.batch.processor;

import com.techstore.billing.domain.port.OrderServicePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

/**
 * ItemProcessor: Validates and transforms orders
 * In this simple case, we just validate that orders are complete
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InvoiceItemProcessor implements ItemProcessor<OrderServicePort.OrderInfo, OrderServicePort.OrderInfo> {

    /**
     * Process an order
     * Returns null if order should be skipped
     */
    @Override
    public OrderServicePort.OrderInfo process(OrderServicePort.OrderInfo order) {
        log.debug("Processing order: {}", order.orderId());

        // Validation 1: Order must have items
        if (order.items() == null || order.items().isEmpty()) {
            log.warn("Skipping order {} - no items", order.orderId());
            return null; // Skip this order
        }

        // Validation 2: Total amount must be positive
        if (order.totalAmount() <= 0) {
            log.warn("Skipping order {} - invalid amount: {}", 
                    order.orderId(), order.totalAmount());
            return null; // Skip this order
        }

        // Validation 3: Customer ID must be present
        if (order.customerId() == null) {
            log.warn("Skipping order {} - missing customer ID", order.orderId());
            return null; // Skip this order
        }

        log.debug("Order {} validated successfully", order.orderId());
        return order; // Pass to writer
    }
}