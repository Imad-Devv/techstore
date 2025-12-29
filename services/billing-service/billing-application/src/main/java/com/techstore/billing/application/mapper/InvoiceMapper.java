package com.techstore.billing.application.mapper;

import com.techstore.billing.application.dto.InvoiceItemResponse;
import com.techstore.billing.application.dto.InvoiceResponse;
import com.techstore.billing.domain.entity.Invoice;
import com.techstore.billing.domain.entity.InvoiceItem;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class InvoiceMapper {

    public InvoiceResponse toResponse(Invoice invoice) {
        return InvoiceResponse.builder()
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
                .items(invoice.getItems().stream()
                        .map(this::toItemResponse)
                        .collect(Collectors.toList()))
                .createdAt(invoice.getCreatedAt())
                .updatedAt(invoice.getUpdatedAt())
                .build();
    }

    private InvoiceItemResponse toItemResponse(InvoiceItem item) {
        return InvoiceItemResponse.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice().getAmount())
                .currency(item.getUnitPrice().getCurrency().getCurrencyCode())
                .subtotal(item.getSubtotal().getAmount())
                .build();
    }
}