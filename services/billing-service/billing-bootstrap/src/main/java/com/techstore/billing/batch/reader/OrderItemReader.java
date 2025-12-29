package com.techstore.billing.batch.reader;

import com.techstore.billing.domain.port.InvoiceRepositoryPort;
import com.techstore.billing.domain.port.OrderServicePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemReader;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.List;

/**
 * ItemReader: Reads delivered orders that don't have invoices yet
 * This component fetches orders from Order Service via REST
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderItemReader implements ItemReader<OrderServicePort.OrderInfo> {

    private final OrderServicePort orderService;
    private final InvoiceRepositoryPort invoiceRepository;
    
    private Iterator<OrderServicePort.OrderInfo> orderIterator;
    private boolean initialized = false;

    /**
     * Read next order
     * Returns null when no more orders to process
     */
    @Override
    public OrderServicePort.OrderInfo read() {
        if (!initialized) {
            initialize();
        }

        if (orderIterator != null && orderIterator.hasNext()) {
            OrderServicePort.OrderInfo order = orderIterator.next();
            log.debug("Read order: {}", order.orderId());
            return order;
        }

        log.info("No more orders to process");
        return null; // Signals end of data
    }

    /**
     * Initialize: Fetch all delivered orders without invoices
     */
    private void initialize() {
        log.info("Initializing OrderItemReader - fetching delivered orders");

        // 1. Récupérer toutes les commandes DELIVERED
        List<OrderServicePort.OrderInfo> deliveredOrders = 
                orderService.getDeliveredOrdersWithoutInvoice();

        log.info("Found {} delivered orders", deliveredOrders.size());

        // 2. Filtrer celles qui n'ont pas déjà de facture
        List<OrderServicePort.OrderInfo> ordersWithoutInvoice = deliveredOrders.stream()
                .filter(order -> !invoiceRepository.existsByOrderId(order.orderId()))
                .toList();

        log.info("Found {} orders without invoice", ordersWithoutInvoice.size());

        this.orderIterator = ordersWithoutInvoice.iterator();
        this.initialized = true;
    }
}