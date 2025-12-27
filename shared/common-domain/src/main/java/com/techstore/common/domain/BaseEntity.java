package com.techstore.common.domain;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Base class for all domain entities following DDD principles.
 * An entity has an identity and a lifecycle.
 */
@Getter
@EqualsAndHashCode(of = "id")
public abstract class BaseEntity {

    protected UUID id;
    protected Instant createdAt;
    protected Instant updatedAt;
    protected Long version;

    protected BaseEntity() {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        this.version = 0L;
    }

    protected BaseEntity(UUID id) {
        this.id = id;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        this.version = 0L;
    }

    /**
     * Updates the timestamp when entity is modified
     */
    protected void markAsUpdated() {
        this.updatedAt = Instant.now();
    }

    /**
     * Check if this entity is new (not persisted yet)
     */
    public boolean isNew() {
        return this.version == 0L;
    }
}