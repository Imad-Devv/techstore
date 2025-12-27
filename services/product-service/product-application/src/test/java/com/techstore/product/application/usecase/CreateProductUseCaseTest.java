package com.techstore.product.application.usecase;

import com.techstore.common.domain.exception.EntityNotFoundException;
import com.techstore.common.domain.valueobject.Money;
import com.techstore.product.application.dto.CreateProductRequest;
import com.techstore.product.application.dto.ProductResponse;
import com.techstore.product.application.mapper.ProductMapper;
import com.techstore.product.domain.entity.Product;
import com.techstore.product.domain.entity.ProductStatus;
import com.techstore.product.domain.port.CategoryRepositoryPort;
import com.techstore.product.domain.port.ProductRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CreateProductUseCase
 */
@ExtendWith(MockitoExtension.class)
class CreateProductUseCaseTest {

    @Mock
    private ProductRepositoryPort productRepository;

    @Mock
    private CategoryRepositoryPort categoryRepository;

    private ProductMapper productMapper;
    private CreateProductUseCase useCase;

    @BeforeEach
    void setUp() {
        productMapper = Mappers.getMapper(ProductMapper.class);
        useCase = new CreateProductUseCase(productRepository, categoryRepository, productMapper);
    }

    @Test
    void shouldCreateProductSuccessfully() {
        // Given
        UUID categoryId = UUID.randomUUID();
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Laptop HP")
                .description("Gaming laptop")
                .price(BigDecimal.valueOf(1500.00).setScale(2, RoundingMode.HALF_UP))
                .currency("EUR")
                .stock(20)
                .categoryId(categoryId)
                .build();

        when(categoryRepository.existsById(categoryId)).thenReturn(true);
        
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product product = invocation.getArgument(0);
            // Simulate DB save with reconstructed entity
            return new Product(
                UUID.randomUUID(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getCategoryId(),
                ProductStatus.ACTIVE
            );
        });

        // When
        ProductResponse response = useCase.execute(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo(request.getName());
        assertThat(response.getPrice()).isEqualTo(request.getPrice());
        assertThat(response.getCurrency()).isEqualTo(request.getCurrency());
        assertThat(response.getStock()).isEqualTo(request.getStock());
        assertThat(response.isAvailable()).isTrue();

        verify(categoryRepository).existsById(categoryId);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldThrowExceptionWhenCategoryDoesNotExist() {
        // Given
        UUID categoryId = UUID.randomUUID();
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Laptop HP")
                .price(BigDecimal.valueOf(1500.00))
                .currency("EUR")
                .stock(20)
                .categoryId(categoryId)
                .build();

        when(categoryRepository.existsById(categoryId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> useCase.execute(request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Category");

        verify(categoryRepository).existsById(categoryId);
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldCreateProductWithCorrectDomainLogic() {
        // Given
        UUID categoryId = UUID.randomUUID();
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Test Product")
                .description("Test")
                .price(BigDecimal.valueOf(99.99))
                .currency("EUR")
                .stock(100)
                .categoryId(categoryId)
                .build();

        when(categoryRepository.existsById(categoryId)).thenReturn(true);
        
        Product[] capturedProduct = new Product[1];
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            capturedProduct[0] = invocation.getArgument(0);
            return new Product(
                UUID.randomUUID(),
                capturedProduct[0].getName(),
                capturedProduct[0].getDescription(),
                capturedProduct[0].getPrice(),
                capturedProduct[0].getStock(),
                capturedProduct[0].getCategoryId(),
                ProductStatus.ACTIVE
            );
        });

        // When
        useCase.execute(request);

        // Then
        assertThat(capturedProduct[0]).isNotNull();
        assertThat(capturedProduct[0].getPrice()).isEqualTo(Money.euro(99.99));
        assertThat(capturedProduct[0].getStatus()).isEqualTo(ProductStatus.ACTIVE);
        assertThat(capturedProduct[0].isNew()).isTrue();
    }
}