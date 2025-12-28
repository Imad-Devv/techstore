package com.techstore.product.application.usecase;

import com.techstore.common.domain.exception.EntityNotFoundException;
import com.techstore.product.application.dto.ProductResponse;
import com.techstore.product.application.dto.UpdateStockRequest;
import com.techstore.product.application.mapper.ProductMapper;
import com.techstore.product.domain.entity.Product;
import com.techstore.product.domain.port.ProductRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;

import java.util.UUID;

/**
 * Use case for updating product stock
 */
@Slf4j
@RequiredArgsConstructor
public class UpdateStockUseCase {

    private final ProductRepositoryPort productRepository;
    private final ProductMapper productMapper;

    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse execute(UUID productId, UpdateStockRequest request) {
        log.info("Updating stock for product: {}, operation: {}, quantity: {}",
                productId, request.getOperation(), request.getQuantity());

        // Find product
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product", productId));

        // Update stock based on operation
        if ("INCREMENT".equals(request.getOperation())) {
            product.incrementStock(request.getQuantity());
        } else if ("DECREMENT".equals(request.getOperation())) {
            product.decrementStock(request.getQuantity());
        } else {
            throw new IllegalArgumentException("Invalid operation: " + request.getOperation());
        }

        // Save updated product
        Product updatedProduct = productRepository.save(product);

        log.info("Stock updated successfully for product: {}, new stock: {}",
                productId, updatedProduct.getStock());

        return productMapper.toResponse(updatedProduct);
    }
}