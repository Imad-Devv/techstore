package com.techstore.billing.batch.writer;

import com.techstore.billing.domain.entity.Invoice;
import com.techstore.billing.domain.entity.InvoiceItem;
import com.techstore.billing.domain.port.InvoiceRepositoryPort;
import com.techstore.billing.domain.port.OrderServicePort;
import com.techstore.common.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ItemWriter: Creates invoices for processed orders
 * Writes data to database and publishes events
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InvoiceItemWriter implements ItemWriter<OrderServicePort.OrderInfo> {

    private final InvoiceRepositoryPort invoiceRepository;

    /**
     * Write a chunk of orders as invoices
     */
    @Override
    public void write(Chunk<? extends OrderServicePort.OrderInfo> chunk) {
        log.info("Writing {} invoices", chunk.size());

        for (OrderServicePort.OrderInfo order : chunk.getItems()) {
            try {
                createInvoice(order);
            } catch (Exception e) {
                log.error("Failed to create invoice for order: {}", order.orderId(), e);
                // Continue with next order
            }
        }
    }

    /**
     * Create and save an invoice for an order
     */
    private void createInvoice(OrderServicePort.OrderInfo order) {
        log.debug("Creating invoice for order: {}", order.orderId());

        // 1. Créer les items de facture
        List<InvoiceItem> invoiceItems = order.items().stream()
                .map(orderItem -> new InvoiceItem(
                        orderItem.productId(),
                        orderItem.productName(),
                        orderItem.quantity(),
                        Money.of(orderItem.unitPrice(), orderItem.currency())
                ))
                .collect(Collectors.toList());

        // 2. Créer la facture
        Invoice invoice = new Invoice(
                order.orderId(),
                order.customerId(),
                LocalDate.now(),
                invoiceItems
        );

        // 3. Finaliser (passer en ISSUED)
        invoice.issue();

        // 4. Sauvegarder (publie automatiquement InvoiceCreatedEvent)
        Invoice savedInvoice = invoiceRepository.save(invoice);

        log.info("Invoice created successfully: {} for order: {}",
                savedInvoice.getInvoiceNumber(), order.orderId());
    }
}
