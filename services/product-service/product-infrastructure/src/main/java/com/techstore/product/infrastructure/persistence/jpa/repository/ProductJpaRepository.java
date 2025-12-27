package com.techstore.product.infrastructure.persistence.jpa.repository;

import com.techstore.product.infrastructure.persistence.jpa.entity.ProductJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for Product
 */
@Repository
public interface ProductJpaRepository extends JpaRepository<ProductJpaEntity, UUID> {

    List<ProductJpaEntity> findByCategoryId(UUID categoryId);

    List<ProductJpaEntity> findByStockLessThanEqual(int threshold);

    List<ProductJpaEntity> findByNameContainingIgnoreCase(String name);
}

