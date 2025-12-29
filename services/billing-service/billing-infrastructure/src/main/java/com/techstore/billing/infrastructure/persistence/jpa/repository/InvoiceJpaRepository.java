package com.techstore.billing.infrastructure.persistence.jpa.repository;

import com.techstore.billing.domain.entity.InvoiceStatus;
import com.techstore.billing.infrastructure.persistence.jpa.entity.InvoiceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InvoiceJpaRepository extends JpaRepository<InvoiceJpaEntity, UUID> {

    Optional<InvoiceJpaEntity> findByInvoiceNumber(String invoiceNumber);

    Optional<InvoiceJpaEntity> findByOrderId(UUID orderId);

    List<InvoiceJpaEntity> findByCustomerId(UUID customerId);

    List<InvoiceJpaEntity> findByStatus(InvoiceStatus status);

    List<InvoiceJpaEntity> findByInvoiceDateBetween(LocalDate startDate, LocalDate endDate);

    boolean existsByOrderId(UUID orderId);

    /**
     * Find overdue invoices
     */
    @Query("SELECT i FROM InvoiceJpaEntity i WHERE i.status = 'ISSUED' AND i.dueDate < :currentDate")
    List<InvoiceJpaEntity> findOverdueInvoices(@Param("currentDate") LocalDate currentDate);

    /**
     * Find invoice with items (fetch join to avoid N+1)
     */
    @Query("SELECT DISTINCT i FROM InvoiceJpaEntity i LEFT JOIN FETCH i.items WHERE i.id = :invoiceId")
    Optional<InvoiceJpaEntity> findByIdWithItems(@Param("invoiceId") UUID invoiceId);
}