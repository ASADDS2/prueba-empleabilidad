package com.company.project.domain.exception;

/**
 * Exception thrown when a business rule is violated
 * Maps to HTTP 400
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }

    public BusinessRuleException(String message, Throwable cause) {
        super(message, cause);
    }
}
