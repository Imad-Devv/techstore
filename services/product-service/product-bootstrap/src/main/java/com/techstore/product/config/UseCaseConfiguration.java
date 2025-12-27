package com.techstore.product.config;

import com.techstore.product.application.mapper.ProductMapper;
import com.techstore.product.application.usecase.*;
import com.techstore.product.domain.port.CategoryRepositoryPort;
import com.techstore.product.domain.port.ProductRepositoryPort;
import org.mapstruct.factory.Mappers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Application Layer Use Cases.
 * Wires domain ports with application use cases.
 */
@Configuration
public class UseCaseConfiguration {

    @Bean
    public ProductMapper productMapper() {
        return Mappers.getMapper(ProductMapper.class);
    }

    @Bean
    public CreateProductUseCase createProductUseCase(
            ProductRepositoryPort productRepository,
            CategoryRepositoryPort categoryRepository,
            ProductMapper productMapper) {
        return new CreateProductUseCase(productRepository, categoryRepository, productMapper);
    }

    @Bean
    public GetProductByIdUseCase getProductByIdUseCase(
            ProductRepositoryPort productRepository,
            ProductMapper productMapper) {
        return new GetProductByIdUseCase(productRepository, productMapper);
    }

    @Bean
    public GetAllProductsUseCase getAllProductsUseCase(
            ProductRepositoryPort productRepository,
            ProductMapper productMapper) {
        return new GetAllProductsUseCase(productRepository, productMapper);
    }

    @Bean
    public UpdateStockUseCase updateStockUseCase(
            ProductRepositoryPort productRepository,
            ProductMapper productMapper) {
        return new UpdateStockUseCase(productRepository, productMapper);
    }

    @Bean
    public DeleteProductUseCase deleteProductUseCase(
            ProductRepositoryPort productRepository) {
        return new DeleteProductUseCase(productRepository);
    }
}