package com.techstore.common.domain;

/**
 * Marker interface for Value Objects in DDD.
 * Value Objects are immutable and defined by their attributes.
 * Two value objects with the same attributes are considered equal.
 */
public interface DomainValueObject {

    /**
     * Validates the value object state
     * @throws IllegalArgumentException if the state is invalid
     */
    default void validate() {
        // Override in implementations if needed
    }
}
