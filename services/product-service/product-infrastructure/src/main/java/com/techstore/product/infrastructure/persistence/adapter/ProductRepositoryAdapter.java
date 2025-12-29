package com.techstore.product.infrastructure.persistence.adapter;

import com.techstore.common.domain.exception.EntityNotFoundException;
import com.techstore.product.domain.entity.Product;
import com.techstore.product.domain.port.EventPublisherPort;
import com.techstore.product.domain.port.ProductRepositoryPort;
import com.techstore.product.infrastructure.persistence.jpa.entity.ProductJpaEntity;
import com.techstore.product.infrastructure.persistence.jpa.mapper.ProductJpaMapper;
import com.techstore.product.infrastructure.persistence.jpa.repository.ProductJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepositoryPort {

    private final ProductJpaRepository jpaRepository;
    private final ProductJpaMapper mapper;
    private final EventPublisherPort eventPublisher;

    @Override
    public Product save(Product product) {
        log.debug("Saving product: {}", product.getId());

        // 1. Vérifier si le produit existe déjà en DB
        Optional<ProductJpaEntity> existingEntity = jpaRepository.findById(product.getId());

        ProductJpaEntity jpaEntity;

        if (existingEntity.isPresent()) {
            // MISE À JOUR : Réutiliser l'entité existante
            jpaEntity = existingEntity.get();

            // Mettre à jour les champs (ne pas créer une nouvelle entité)
            jpaEntity.setName(product.getName());
            jpaEntity.setDescription(product.getDescription());
            jpaEntity.setPrice(product.getPrice().getAmount());
            jpaEntity.setCurrency(product.getPrice().getCurrency().getCurrencyCode());
            jpaEntity.setStock(product.getStock());
            jpaEntity.setCategoryId(product.getCategoryId());
            jpaEntity.setStatus(product.getStatus());
            jpaEntity.setVersion(product.getVersion());

        } else {
            // CRÉATION : Nouvelle entité
            jpaEntity = mapper.toJpaEntity(product);
        }

        jpaEntity.setUpdatedAt(Instant.now());

        // 2. Sauvegarder
        ProductJpaEntity saved = jpaRepository.save(jpaEntity);

        // 3. Publier les événements
        product.getDomainEvents().forEach(event -> {
            log.debug("Publishing domain event: {}", event.getClass().getSimpleName());
            eventPublisher.publish(event);
        });
        product.clearDomainEvents();

        // 4. Retourner le domain entity
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Product> findById(UUID id) {
        log.debug("Finding product by id: {}", id);
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Product> findAll() {
        log.debug("Finding all products");
        return jpaRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findByCategoryId(UUID categoryId) {
        log.debug("Finding products by category: {}", categoryId);
        return jpaRepository.findByCategoryId(categoryId)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findByStockLessThanEqual(int threshold) {
        log.debug("Finding products with low stock: {}", threshold);
        return jpaRepository.findByStockLessThanEqual(threshold)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findByNameContainingIgnoreCase(String name) {
        log.debug("Finding products by name containing: {}", name);
        return jpaRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(UUID id) {
        log.debug("Deleting product: {}", id);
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