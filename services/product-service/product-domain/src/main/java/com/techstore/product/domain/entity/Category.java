package com.techstore.product.domain.entity;

import com.techstore.common.domain.BaseEntity;
import lombok.Getter;

import java.util.UUID;

/**
 * Category aggregate root.
 * Represents a product category in the domain.
 */
@Getter
public class Category extends BaseEntity {

    private String name;
    private String description;
    private boolean active;

    // Constructor pour création
    public Category(String name, String description) {
        super();
        validateName(name);
        this.name = name;
        this.description = description;
        this.active = true;
    }

    // Constructor pour reconstruction (depuis DB)
    public Category(UUID id, String name, String description, boolean active) {
        super(id);
        this.name = name;
        this.description = description;
        this.active = active;
    }

    // Business methods
    public void updateName(String newName) {
        validateName(newName);
        this.name = newName;
        markAsUpdated();
    }

    public void updateDescription(String newDescription) {
        this.description = newDescription;
        markAsUpdated();
    }

    public void activate() {
        this.active = true;
        markAsUpdated();
    }

    public void deactivate() {
        this.active = false;
        markAsUpdated();
    }

    // Validation
    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be null or empty");
        }
        if (name.length() > 100) {
            throw new IllegalArgumentException("Category name cannot exceed 100 characters");
        }
    }
}