package com.techstore.product.domain.port;

import com.techstore.product.domain.entity.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port for Product persistence.
 * This interface is defined in the domain and implemented in the infrastructure.
 */
public interface ProductRepositoryPort {

    /**
     * Save a product
     */
    Product save(Product product);
    
    /**
     * Find product by ID
     */
    Optional<Product> findById(UUID id);

    /**
     * Find all products
     */
    List<Product> findAll();

    /**
     * Find products by category
     */
    List<Product> findByCategoryId(UUID categoryId);

    /**
     * Find products with low stock
     */
    List<Product> findByStockLessThanEqual(int threshold);

    /**
     * Find products by name containing (case insensitive)
     */
    List<Product> findByNameContainingIgnoreCase(String name);

    /**
     * Delete product by ID
     */
    void deleteById(UUID id);

    /**
     * Check if product exists by ID
     */
    boolean existsById(UUID id);

    /**
     * Count all products
     */
    long count();
}