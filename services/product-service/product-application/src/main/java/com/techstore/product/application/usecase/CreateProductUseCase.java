package com.techstore.product.application.usecase;

import com.techstore.common.application.UseCase;
import com.techstore.common.domain.exception.EntityNotFoundException;
import com.techstore.common.domain.valueobject.Money;
import com.techstore.product.application.dto.CreateProductRequest;
import com.techstore.product.application.dto.ProductResponse;
import com.techstore.product.application.mapper.ProductMapper;
import com.techstore.product.domain.entity.Product;
import com.techstore.product.domain.port.CategoryRepositoryPort;
import com.techstore.product.domain.port.ProductRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;

/**
 * Use case for creating a new product.
 * Validates category existence and saves the product.
 */
@Slf4j
@RequiredArgsConstructor
public class CreateProductUseCase implements UseCase<CreateProductRequest, ProductResponse> {

    private final ProductRepositoryPort productRepository;
    private final CategoryRepositoryPort categoryRepository;
    private final ProductMapper productMapper;

    @Override
    @CacheEvict(value = "products", key = "'all'")
    public ProductResponse execute(CreateProductRequest request) {
        log.info("Creating product: {}", request.getName());

        // Validate category exists
        if (!categoryRepository.existsById(request.getCategoryId())) {
            throw new EntityNotFoundException("Category", request.getCategoryId());
        }

        // Create Money value object
        Money price = Money.of(request.getPrice(), request.getCurrency());

        // Create Product entity using domain constructor
        Product product = new Product(
                request.getName(),
                request.getDescription(),
                price,
                request.getStock(),
                request.getCategoryId()
        );

        // Save product
        Product savedProduct = productRepository.save(product);

        log.info("Product created successfully with ID: {}", savedProduct.getId());

        // Map to response DTO
        return productMapper.toResponse(savedProduct);
    }
}