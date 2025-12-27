package com.techstore.product.application.usecase;

import com.techstore.common.application.UseCase;
import com.techstore.product.application.dto.ProductResponse;
import com.techstore.product.application.mapper.ProductMapper;
import com.techstore.product.domain.port.ProductRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Use case for getting all products
 */
@Slf4j
@RequiredArgsConstructor
public class GetAllProductsUseCase implements UseCase<Void, List<ProductResponse>> {

    private final ProductRepositoryPort productRepository;
    private final ProductMapper productMapper;

    @Override
    @Cacheable(value = "products", key = "'all'")
    public List<ProductResponse> execute(Void input) {
        log.debug("Getting all products");

        return productRepository.findAll()
                .stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }
}