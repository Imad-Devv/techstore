package com.techstore.common.domain.exception;

/**
 * Thrown when an entity is not found
 */
public class EntityNotFoundException extends DomainException {
    public EntityNotFoundException(String entityName, Object id) {
        super(String.format("%s with id '%s' not found", entityName, id));
    }
}
