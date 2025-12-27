package com.techstore.product.infrastructure.persistence.jpa.mapper;

import com.techstore.product.domain.entity.Category;
import com.techstore.product.infrastructure.persistence.jpa.entity.CategoryJpaEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper between Category domain entity and CategoryJpaEntity
 */
@Component
public class CategoryJpaMapper {

    public Category toDomain(CategoryJpaEntity jpaEntity) {
        return new Category(
                jpaEntity.getId(),
                jpaEntity.getName(),
                jpaEntity.getDescription(),
                jpaEntity.isActive()
        );
    }

    public CategoryJpaEntity toJpaEntity(Category category) {
        return CategoryJpaEntity.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .active(category.isActive())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                // IMPORTANT: Ne pas set version pour permettre à JPA de détecter si c'est nouveau
                .version(category.isNew() ? null : category.getVersion())
                .build();
    }

    public void updateJpaEntity(Category category, CategoryJpaEntity jpaEntity) {
        jpaEntity.setName(category.getName());
        jpaEntity.setDescription(category.getDescription());
        jpaEntity.setActive(category.isActive());
    }
}