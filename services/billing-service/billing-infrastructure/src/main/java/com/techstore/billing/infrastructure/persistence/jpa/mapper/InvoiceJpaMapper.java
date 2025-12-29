package com.techstore.billing.infrastructure.persistence.jpa.mapper;

import com.techstore.billing.domain.entity.Invoice;
import com.techstore.billing.domain.entity.InvoiceItem;
import com.techstore.billing.infrastructure.persistence.jpa.entity.InvoiceJpaEntity;
import com.techstore.billing.infrastructure.persistence.jpa.entity.InvoiceItemJpaEntity;
import com.techstore.common.domain.valueobject.Money;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class InvoiceJpaMapper {

    /**
     * Convert Domain Invoice to JPA Entity
     */
    public InvoiceJpaEntity toJpaEntity(Invoice invoice) {
        InvoiceJpaEntity jpaEntity = InvoiceJpaEntity.builder()
                .id(invoice.getId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .orderId(invoice.getOrderId())
                .customerId(invoice.getCustomerId())
                .invoiceDate(invoice.getInvoiceDate())
                .dueDate(invoice.getDueDate())
                .totalAmount(invoice.getTotalAmount().getAmount())
                .taxAmount(invoice.getTaxAmount().getAmount())
                .totalWithTax(invoice.getTotalWithTax().getAmount())
                .currency(invoice.getTotalAmount().getCurrency().getCurrencyCode())
                .status(invoice.getStatus())
                .createdAt(invoice.getCreatedAt())
                .updatedAt(invoice.getUpdatedAt())
                .version(invoice.isNew() ? null : invoice.getVersion())
                .build();

        // Map items
        invoice.getItems().forEach(item -> {
            InvoiceItemJpaEntity itemJpa = toJpaEntity(item);
            jpaEntity.addItem(itemJpa);
        });

        return jpaEntity;
    }

    /**
     * Convert JPA Entity to Domain Invoice
     */
    public Invoice toDomain(InvoiceJpaEntity jpaEntity) {
        Money totalAmount = Money.of(jpaEntity.getTotalAmount(), jpaEntity.getCurrency());
        Money taxAmount = Money.of(jpaEntity.getTaxAmount(), jpaEntity.getCurrency());
        Money totalWithTax = Money.of(jpaEntity.getTotalWithTax(), jpaEntity.getCurrency());

        var items = jpaEntity.getItems().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());

        return new Invoice(
                jpaEntity.getId(),
                jpaEntity.getInvoiceNumber(),
                jpaEntity.getOrderId(),
                jpaEntity.getCustomerId(),
                jpaEntity.getInvoiceDate(),
                jpaEntity.getDueDate(),
                totalAmount,
                taxAmount,
                totalWithTax,
                jpaEntity.getStatus(),
                items
        );
    }

    /**
     * Convert Domain InvoiceItem to JPA Entity
     */
    private InvoiceItemJpaEntity toJpaEntity(InvoiceItem item) {
        return InvoiceItemJpaEntity.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice().getAmount())
                .currency(item.getUnitPrice().getCurrency().getCurrencyCode())
                .subtotal(item.getSubtotal().getAmount())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .version(item.isNew() ? null : item.getVersion())
                .build();
    }

    /**
     * Convert JPA Entity to Domain InvoiceItem
     */
    private InvoiceItem toDomain(InvoiceItemJpaEntity jpaEntity) {
        Money unitPrice = Money.of(jpaEntity.getUnitPrice(), jpaEntity.getCurrency());
        Money subtotal = Money.of(jpaEntity.getSubtotal(), jpaEntity.getCurrency());

        return new InvoiceItem(
                jpaEntity.getId(),
                jpaEntity.getProductId(),
                jpaEntity.getProductName(),
                jpaEntity.getQuantity(),
                unitPrice,
                subtotal
        );
    }
}