package com.techstore.common.domain.exception;

/**
 * Thrown when an entity state is invalid
 */
public class InvalidEntityStateException extends DomainException {
    public InvalidEntityStateException(String message) {
        super(message);
    }
}
