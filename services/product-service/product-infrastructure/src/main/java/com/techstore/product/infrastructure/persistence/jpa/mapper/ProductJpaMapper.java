package com.techstore.product.infrastructure.persistence.jpa.mapper;

import com.techstore.common.domain.valueobject.Money;
import com.techstore.product.domain.entity.Product;
import com.techstore.product.infrastructure.persistence.jpa.entity.ProductJpaEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper between Product domain entity and ProductJpaEntity.
 * Manual mapping to respect domain encapsulation.
 */
@Component
public class ProductJpaMapper {

    /**
     * Convert JPA entity to domain entity
     */
    public Product toDomain(ProductJpaEntity jpaEntity) {
        Money price = Money.of(jpaEntity.getPrice(), jpaEntity.getCurrency());

        return new Product(
                jpaEntity.getId(),
                jpaEntity.getName(),
                jpaEntity.getDescription(),
                price,
                jpaEntity.getStock(),
                jpaEntity.getCategoryId(),
                jpaEntity.getStatus()
        );
    }

    /**
     * Convert domain entity to JPA entity
     */
    public ProductJpaEntity toJpaEntity(Product product) {
        return ProductJpaEntity.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice().getAmount())
                .currency(product.getPrice().getCurrency().getCurrencyCode())
                .stock(product.getStock())
                .categoryId(product.getCategoryId())
                .status(product.getStatus())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                // IMPORTANT: Ne pas set version pour permettre à JPA de détecter si c'est nouveau
                .version(product.isNew() ? null : product.getVersion())
                .build();
    }

    /**
     * Update JPA entity from domain entity (for updates)
     */
    public void updateJpaEntity(Product product, ProductJpaEntity jpaEntity) {
        jpaEntity.setName(product.getName());
        jpaEntity.setDescription(product.getDescription());
        jpaEntity.setPrice(product.getPrice().getAmount());
        jpaEntity.setCurrency(product.getPrice().getCurrency().getCurrencyCode());
        jpaEntity.setStock(product.getStock());
        jpaEntity.setStatus(product.getStatus());
        // createdAt, updatedAt, version handled by JPA
    }
}