package com.company.project.domain.exception;

/**
 * Exception thrown when authentication is required but not provided
 * Maps to HTTP 401
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}
