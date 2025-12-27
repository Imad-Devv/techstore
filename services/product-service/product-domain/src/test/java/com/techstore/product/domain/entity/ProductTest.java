package com.techstore.product.domain.entity;

import com.techstore.common.domain.exception.BusinessRuleViolationException;
import com.techstore.common.domain.exception.InsufficientStockException;
import com.techstore.common.domain.valueobject.Money;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for Product domain entity
 */
class ProductTest {

    @Test
    void shouldCreateProductWithValidData() {
        // Given
        String name = "Laptop Dell XPS";
        String description = "High performance laptop";
        Money price = Money.euro(1299.99);
        int stock = 50;
        UUID categoryId = UUID.randomUUID();

        // When
        Product product = new Product(name, description, price, stock, categoryId);

        // Then
        assertThat(product).isNotNull();
        assertThat(product.getId()).isNotNull();
        assertThat(product.getName()).isEqualTo(name);
        assertThat(product.getDescription()).isEqualTo(description);
        assertThat(product.getPrice()).isEqualTo(price);
        assertThat(product.getStock()).isEqualTo(stock);
        assertThat(product.getCategoryId()).isEqualTo(categoryId);
        assertThat(product.getStatus()).isEqualTo(ProductStatus.ACTIVE);
        assertThat(product.isNew()).isTrue();
        assertThat(product.isAvailable()).isTrue();
    }

    @Test
    void shouldThrowExceptionWhenNameIsNull() {
        // Given
        Money price = Money.euro(100.0);
        UUID categoryId = UUID.randomUUID();

        // When & Then
        assertThatThrownBy(() -> new Product(null, "desc", price, 10, categoryId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("name cannot be null");
    }

    @Test
    void shouldThrowExceptionWhenPriceIsNegative() {
        // Given
        UUID categoryId = UUID.randomUUID();

        // When & Then
        assertThatThrownBy(() -> new Product("Product", "desc", Money.euro(-10.0), 10, categoryId))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldDecrementStockSuccessfully() {
        // Given
        Product product = new Product("Product", "desc", Money.euro(100.0), 50, UUID.randomUUID());
        int decrementAmount = 10;

        // When
        product.decrementStock(decrementAmount);

        // Then
        assertThat(product.getStock()).isEqualTo(40);
        assertThat(product.getDomainEvents()).hasSize(2); // Created + StockUpdated
    }

    @Test
    void shouldThrowExceptionWhenDecrementingMoreThanAvailableStock() {
        // Given
        Product product = new Product("Product", "desc", Money.euro(100.0), 10, UUID.randomUUID());

        // When & Then
        assertThatThrownBy(() -> product.decrementStock(20))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock");
    }

    @Test
    void shouldIncrementStockSuccessfully() {
        // Given
        Product product = new Product("Product", "desc", Money.euro(100.0), 50, UUID.randomUUID());
        int incrementAmount = 25;

        // When
        product.incrementStock(incrementAmount);

        // Then
        assertThat(product.getStock()).isEqualTo(75);
    }

    @Test
    void shouldDeactivateProduct() {
        // Given
        Product product = new Product("Product", "desc", Money.euro(100.0), 50, UUID.randomUUID());

        // When
        product.deactivate();

        // Then
        assertThat(product.getStatus()).isEqualTo(ProductStatus.INACTIVE);
        assertThat(product.isAvailable()).isFalse();
    }

    @Test
    void shouldThrowExceptionWhenDeactivatingAlreadyInactiveProduct() {
        // Given
        Product product = new Product("Product", "desc", Money.euro(100.0), 50, UUID.randomUUID());
        product.deactivate();

        // When & Then
        assertThatThrownBy(() -> product.deactivate())
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("already inactive");
    }

    @Test
    void shouldDetectLowStock() {
        // Given
        Product product = new Product("Product", "desc", Money.euro(100.0), 5, UUID.randomUUID());

        // When & Then
        assertThat(product.hasLowStock(10)).isTrue();
        assertThat(product.hasLowStock(3)).isFalse();
    }

    @Test
    void shouldUpdatePrice() {
        // Given
        Product product = new Product("Product", "desc", Money.euro(100.0), 50, UUID.randomUUID());
        Money newPrice = Money.euro(150.0);

        // When
        product.updatePrice(newPrice);

        // Then
        assertThat(product.getPrice()).isEqualTo(newPrice);
    }

    @Test
    void shouldRegisterDomainEventsOnCreation() {
        // Given & When
        Product product = new Product("Product", "desc", Money.euro(100.0), 50, UUID.randomUUID());

        // Then
        assertThat(product.getDomainEvents()).hasSize(1);
        assertThat(product.getDomainEvents().get(0).getClass().getSimpleName())
                .isEqualTo("ProductCreatedEvent");
    }

    @Test
    void shouldClearDomainEvents() {
        // Given
        Product product = new Product("Product", "desc", Money.euro(100.0), 50, UUID.randomUUID());
        assertThat(product.getDomainEvents()).isNotEmpty();

        // When
        product.clearDomainEvents();

        // Then
        assertThat(product.getDomainEvents()).isEmpty();
    }
}