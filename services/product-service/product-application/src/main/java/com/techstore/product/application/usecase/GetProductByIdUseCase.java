package com.techstore.product.application.usecase;

import com.techstore.common.application.UseCase;
import com.techstore.common.domain.exception.EntityNotFoundException;
import com.techstore.product.application.dto.ProductResponse;
import com.techstore.product.application.mapper.ProductMapper;
import com.techstore.product.domain.entity.Product;
import com.techstore.product.domain.port.ProductRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;

import java.util.UUID;

/**
 * Use case for getting a product by ID
 */
@Slf4j
@RequiredArgsConstructor
public class GetProductByIdUseCase implements UseCase<UUID, ProductResponse> {

    private final ProductRepositoryPort productRepository;
    private final ProductMapper productMapper;

    @Override
    @Cacheable(value = "products", key = "#productId", unless = "#result == null")
    public ProductResponse execute(UUID productId) {
        log.debug("Getting product by ID: {}", productId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product", productId));

        return productMapper.toResponse(product);
    }
}