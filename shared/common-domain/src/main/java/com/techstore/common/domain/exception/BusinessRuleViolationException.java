package com.techstore.common.domain.exception;

/**
 * Thrown when a business rule is violated
 */
public class BusinessRuleViolationException extends DomainException {
    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
