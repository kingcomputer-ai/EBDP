package com.ebdp.repair.exception;

/**
 * Thrown when a user tries to view or modify a record they do not own.
 */
public class UnauthorizedAccessException extends RuntimeException {
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
