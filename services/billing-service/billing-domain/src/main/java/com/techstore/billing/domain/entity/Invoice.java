package com.techstore.billing.domain.entity;

import com.techstore.common.domain.BaseEntity;
import com.techstore.common.domain.valueobject.Money;
import com.techstore.billing.domain.event.InvoiceCreatedEvent;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Invoice aggregate root.
 * Represents a billing invoice for a delivered order.
 */
@Getter
public class Invoice extends BaseEntity {

    private String invoiceNumber;      // Ex: INV-2025-00001
    private UUID orderId;              // Référence à la commande
    private UUID customerId;
    private LocalDate invoiceDate;
    private LocalDate dueDate;         // Date d'échéance (J+30)
    private Money totalAmount;
    private Money taxAmount;           // TVA (20%)
    private Money totalWithTax;
    private InvoiceStatus status;
    private List<InvoiceItem> items;
    private final List<Object> domainEvents = new ArrayList<>();

    // Constructor pour création
    public Invoice(UUID orderId, UUID customerId, LocalDate invoiceDate, List<InvoiceItem> items) {
        super();
        validateCreation(orderId, customerId, invoiceDate, items);

        this.invoiceNumber = generateInvoiceNumber();
        this.orderId = orderId;
        this.customerId = customerId;
        this.invoiceDate = invoiceDate;
        this.dueDate = invoiceDate.plusDays(30);
        this.items = new ArrayList<>(items);
        this.status = InvoiceStatus.DRAFT;
        
        calculateAmounts();
        
        registerEvent(new InvoiceCreatedEvent(
            this.id, 
            this.invoiceNumber, 
            this.orderId, 
            this.customerId,
            this.totalWithTax
        ));
    }

    // Constructor pour reconstruction (depuis DB)
    public Invoice(UUID id, String invoiceNumber, UUID orderId, UUID customerId,
                   LocalDate invoiceDate, LocalDate dueDate, Money totalAmount,
                   Money taxAmount, Money totalWithTax, InvoiceStatus status,
                   List<InvoiceItem> items) {
        super(id);
        this.invoiceNumber = invoiceNumber;
        this.orderId = orderId;
        this.customerId = customerId;
        this.invoiceDate = invoiceDate;
        this.dueDate = dueDate;
        this.totalAmount = totalAmount;
        this.taxAmount = taxAmount;
        this.totalWithTax = totalWithTax;
        this.status = status;
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
    }

    /**
     * Génère un numéro de facture unique
     */
    private String generateInvoiceNumber() {
        // Format: INV-YYYY-XXXXX
        int year = LocalDate.now().getYear();
        String randomPart = String.format("%05d", (int) (Math.random() * 99999));
        return String.format("INV-%d-%s", year, randomPart);
    }

    /**
     * Calcule les montants (HT, TVA, TTC)
     */
    private void calculateAmounts() {
        // Total HT (Hors Taxe)
        this.totalAmount = items.stream()
                .map(InvoiceItem::getSubtotal)
                .reduce(Money.euro(0), Money::add);

        // TVA 20%
        this.taxAmount = totalAmount.multiply(0.20);

        // Total TTC (Toutes Taxes Comprises)
        this.totalWithTax = totalAmount.add(taxAmount);
    }

    /**
     * Finaliser la facture (passer en ISSUED)
     */
    public void issue() {
        if (status != InvoiceStatus.DRAFT) {
            throw new IllegalStateException(
                "Only DRAFT invoices can be issued. Current status: " + status);
        }

        this.status = InvoiceStatus.ISSUED;
        markAsUpdated();
    }

    /**
     * Marquer comme payée
     */
    public void markAsPaid() {
        if (status != InvoiceStatus.ISSUED) {
            throw new IllegalStateException(
                "Only ISSUED invoices can be paid. Current status: " + status);
        }

        this.status = InvoiceStatus.PAID;
        markAsUpdated();
    }

    /**
     * Marquer comme en retard
     */
    public void markAsOverdue() {
        if (status != InvoiceStatus.ISSUED) {
            throw new IllegalStateException(
                "Only ISSUED invoices can be marked as overdue");
        }

        this.status = InvoiceStatus.OVERDUE;
        markAsUpdated();
    }

    /**
     * Annuler la facture
     */
    public void cancel() {
        if (status == InvoiceStatus.PAID) {
            throw new IllegalStateException("Cannot cancel a paid invoice");
        }

        this.status = InvoiceStatus.CANCELLED;
        markAsUpdated();
    }

    /**
     * Vérifier si la facture est en retard
     */
    public boolean isOverdue() {
        return status == InvoiceStatus.ISSUED && 
               LocalDate.now().isAfter(dueDate);
    }

    // Domain events management
    private void registerEvent(Object event) {
        this.domainEvents.add(event);
    }

    public List<Object> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public void clearDomainEvents() {
        this.domainEvents.clear();
    }

    // Validation
    private void validateCreation(UUID orderId, UUID customerId, 
                                   LocalDate invoiceDate, List<InvoiceItem> items) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        if (customerId == null) {
            throw new IllegalArgumentException("Customer ID cannot be null");
        }
        if (invoiceDate == null) {
            throw new IllegalArgumentException("Invoice date cannot be null");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Invoice must have at least one item");
        }
    }

    public List<InvoiceItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}