package com.techstore.billing.domain.entity;

/**
 * Invoice status lifecycle:
 * DRAFT → ISSUED → PAID
 *    ↓       ↓
 * CANCELLED  OVERDUE
 */
public enum InvoiceStatus {
    DRAFT,       // Facture créée, pas encore émise
    ISSUED,      // Facture émise, en attente de paiement
    PAID,        // Facture payée
    OVERDUE,     // Facture en retard (échéance dépassée)
    CANCELLED    // Facture annulée
}