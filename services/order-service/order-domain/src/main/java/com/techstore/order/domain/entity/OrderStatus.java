package com.techstore.order.domain.entity;

/**
 * Order status lifecycle.
 * 
 * Flow:
 * PENDING → CONFIRMED → SHIPPED → DELIVERED
 *    ↓
 * CANCELLED (possible before DELIVERED)
 */

public enum OrderStatus {
    PENDING,      // Commande créée, en attente de confirmation
    CONFIRMED,    // Commande confirmée, stock réservé
    SHIPPED,      // Commande expédiée
    DELIVERED,    // Commande livrée
    CANCELLED;    // Commande annulée

    /**
     * Vérifie si un changement de statut est valide
     */
    public boolean canTransitionTo(OrderStatus newStatus) {
        return switch (this) {
            case PENDING -> newStatus == CONFIRMED || newStatus == CANCELLED;
            case CONFIRMED -> newStatus == SHIPPED || newStatus == CANCELLED;
            case SHIPPED -> newStatus == DELIVERED || newStatus == CANCELLED;
            case DELIVERED -> false; // État final
            case CANCELLED -> false; // État final
        };
    }
}