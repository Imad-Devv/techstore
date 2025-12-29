package com.techstore.billing.domain.port;

import java.util.List;
import java.util.UUID;

/**
 * Output Port for communicating with Order Service
 */
public interface OrderServicePort {

    /**
     * Récupère les commandes livrées (DELIVERED) qui n'ont pas encore de facture
     */
    List<OrderInfo> getDeliveredOrdersWithoutInvoice();

    /**
     * Récupère les détails d'une commande spécifique
     */
    OrderInfo getOrderById(UUID orderId);

    /**
     * DTO pour les informations de commande
     */
    record OrderInfo(
            UUID orderId,
            UUID customerId,
            List<OrderItemInfo> items,
            double totalAmount,
            String currency
    ) {}

    /**
     * DTO pour les items de commande
     */
    record OrderItemInfo(
            UUID productId,
            String productName,
            int quantity,
            double unitPrice,
            String currency
    ) {}
}