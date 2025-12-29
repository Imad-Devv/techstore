package com.techstore.product.infrastructure.persistence.adapter;

import com.techstore.product.domain.entity.Category;
import com.techstore.product.domain.port.CategoryRepositoryPort;
import com.techstore.product.infrastructure.persistence.jpa.entity.CategoryJpaEntity;
import com.techstore.product.infrastructure.persistence.jpa.mapper.CategoryJpaMapper;
import com.techstore.product.infrastructure.persistence.jpa.repository.CategoryJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Adapter implementing CategoryRepositoryPort using JPA
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CategoryRepositoryAdapter implements CategoryRepositoryPort {

    private final CategoryJpaRepository jpaRepository;
    private final CategoryJpaMapper mapper;

    @Override
    public Category save(Category category) {
        log.debug("Saving category: {}", category.getId());

        // SIMPLE : Toujours mapper vers JPA entity
        CategoryJpaEntity jpaEntity = mapper.toJpaEntity(category);

        // Hibernate détecte automatiquement si c'est une création ou une mise à jour
        // grâce à l'ID et la version (@Version)
        CategoryJpaEntity saved = jpaRepository.save(jpaEntity);

        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Category> findById(UUID id) {
        log.debug("Finding category by id: {}", id);
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Category> findAll() {
        log.debug("Finding all categories");
        return jpaRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Category> findByActive(boolean active) {
        log.debug("Finding categories by active: {}", active);
        return jpaRepository.findByActive(active)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(UUID id) {
        log.debug("Deleting category: {}", id);
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }
}