// order-domain/port/ProductServicePort.java
package com.techstore.order.domain.port;

import java.util.UUID;

/**
 * Output Port pour communiquer avec Product Service.
 * Permet de récupérer les infos produits et vérifier le stock.
 */
public interface ProductServicePort {

    /**
     * Récupère les informations d'un produit
     */
    ProductInfo getProductInfo(UUID productId);

    /**
     * Vérifie et réserve le stock pour une commande
     * @throws InsufficientStockException si stock insuffisant
     */
    void reserveStock(UUID productId, int quantity);

    /**
     * Libère le stock (en cas d'annulation)
     */
    void releaseStock(UUID productId, int quantity);

    /**
     * DTO pour les informations produit
     */
    record ProductInfo(
            UUID id,
            String name,
            double price,
            String currency,
            int availableStock
    ) {}
}