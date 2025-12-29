package com.techstore.billing.infrastructure.persistence.jpa.adapter;

import com.techstore.billing.domain.entity.Invoice;
import com.techstore.billing.domain.entity.InvoiceStatus;
import com.techstore.billing.domain.port.EventPublisherPort;
import com.techstore.billing.domain.port.InvoiceRepositoryPort;
import com.techstore.billing.infrastructure.persistence.jpa.entity.InvoiceJpaEntity;
import com.techstore.billing.infrastructure.persistence.jpa.mapper.InvoiceJpaMapper;
import com.techstore.billing.infrastructure.persistence.jpa.repository.InvoiceJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class InvoiceRepositoryAdapter implements InvoiceRepositoryPort {

    private final InvoiceJpaRepository jpaRepository;
    private final InvoiceJpaMapper mapper;
    private final EventPublisherPort eventPublisher;

    @Override
    public Invoice save(Invoice invoice) {
        log.debug("Saving invoice: {}", invoice.getId());

        Optional<InvoiceJpaEntity> existingEntity = jpaRepository.findById(invoice.getId());

        // 1. Convert to JPA entity
        InvoiceJpaEntity jpaEntity;

        if (existingEntity.isPresent()) {
            // MISE À JOUR : Charger et modifier l'entité existante
            log.debug("Updating existing invoice: {}", invoice.getId());

            // MISE À JOUR : Réutiliser l'entité existante
            jpaEntity = existingEntity.get();

            // Mettre à jour les champs
            jpaEntity.setStatus(invoice.getStatus());
            jpaEntity.setDueDate(invoice.getDueDate());
            jpaEntity.setTotalAmount(invoice.getTotalAmount().getAmount());
            jpaEntity.setTaxAmount(invoice.getTaxAmount().getAmount());
            jpaEntity.setTotalWithTax(invoice.getTotalWithTax().getAmount());
            jpaEntity.setUpdatedAt(invoice.getUpdatedAt());

        } else {
            // CRÉATION : Nouvelle entité
            log.debug("Creating new invoice");
            jpaEntity = mapper.toJpaEntity(invoice);
        }

        jpaEntity.setUpdatedAt(Instant.now());

        // Sauvegarder
        InvoiceJpaEntity saved = jpaRepository.save(jpaEntity);

        // Publier les événements
        invoice.getDomainEvents().forEach(event -> {
            log.debug("Publishing domain event: {}", event.getClass().getSimpleName());
            eventPublisher.publish(event);
        });
        invoice.clearDomainEvents();

        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Invoice> findById(UUID id) {
        log.debug("Finding invoice by id: {}", id);
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Invoice> findByInvoiceNumber(String invoiceNumber) {
        log.debug("Finding invoice by number: {}", invoiceNumber);
        return jpaRepository.findByInvoiceNumber(invoiceNumber)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Invoice> findByOrderId(UUID orderId) {
        log.debug("Finding invoice by order id: {}", orderId);
        return jpaRepository.findByOrderId(orderId)
                .map(mapper::toDomain);
    }

    @Override
    public List<Invoice> findAll() {
        log.debug("Finding all invoices");
        return jpaRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Invoice> findByCustomerId(UUID customerId) {
        log.debug("Finding invoices by customer: {}", customerId);
        return jpaRepository.findByCustomerId(customerId)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Invoice> findByStatus(InvoiceStatus status) {
        log.debug("Finding invoices by status: {}", status);
        return jpaRepository.findByStatus(status)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Invoice> findByInvoiceDateBetween(LocalDate startDate, LocalDate endDate) {
        log.debug("Finding invoices between {} and {}", startDate, endDate);
        return jpaRepository.findByInvoiceDateBetween(startDate, endDate)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Invoice> findOverdueInvoices(LocalDate currentDate) {
        log.debug("Finding overdue invoices as of {}", currentDate);
        return jpaRepository.findOverdueInvoices(currentDate)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByOrderId(UUID orderId) {
        return jpaRepository.existsByOrderId(orderId);
    }

    @Override
    public void deleteById(UUID id) {
        log.debug("Deleting invoice: {}", id);
        jpaRepository.deleteById(id);
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }
}