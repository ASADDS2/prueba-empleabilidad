package com.company.project.domain.exception;

/**
 * Exception thrown when a user attempts an operation they're not authorized to
 * perform
 * Maps to HTTP 403
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }

    public ForbiddenException(String message, Throwable cause) {
        super(message, cause);
    }
}
