package com.techstore.billing.domain.port;

import com.techstore.billing.domain.entity.Invoice;
import com.techstore.billing.domain.entity.InvoiceStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output Port for Invoice persistence
 */
public interface InvoiceRepositoryPort {

    Invoice save(Invoice invoice);

    Optional<Invoice> findById(UUID id);

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    Optional<Invoice> findByOrderId(UUID orderId);

    List<Invoice> findAll();

    List<Invoice> findByCustomerId(UUID customerId);

    List<Invoice> findByStatus(InvoiceStatus status);

    List<Invoice> findByInvoiceDateBetween(LocalDate startDate, LocalDate endDate);

    List<Invoice> findOverdueInvoices(LocalDate currentDate);

    boolean existsByOrderId(UUID orderId);

    void deleteById(UUID id);

    long count();
}