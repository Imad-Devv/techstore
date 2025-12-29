package com.techstore.product.domain.port;

import com.techstore.product.domain.entity.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Output port for Category persistence.
 */
public interface CategoryRepositoryPort {

    Category save(Category category);

    Optional<Category> findById(UUID id);

    List<Category> findAll();

    List<Category> findByActive(boolean active);

    void deleteById(UUID id);

    boolean existsById(UUID id);

    long count();
}