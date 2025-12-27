package com.techstore.product.application.usecase;

import com.techstore.common.application.UseCase;
import com.techstore.common.domain.exception.EntityNotFoundException;
import com.techstore.product.domain.port.ProductRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;

import java.util.UUID;

/**
 * Use case for deleting a product
 */
@Slf4j
@RequiredArgsConstructor
public class DeleteProductUseCase implements UseCase<UUID, Void> {

    private final ProductRepositoryPort productRepository;

    @Override
    @CacheEvict(value = "products", allEntries = true)
    public Void execute(UUID productId) {
        log.info("Deleting product: {}", productId);

        // Verify product exists
        if (!productRepository.existsById(productId)) {
            throw new EntityNotFoundException("Product", productId);
        }

        // Delete product
        productRepository.deleteById(productId);

        log.info("Product deleted successfully: {}", productId);

        return null;
    }
}