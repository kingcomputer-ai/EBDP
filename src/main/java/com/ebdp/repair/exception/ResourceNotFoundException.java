package com.ebdp.repair.exception;

/**
 * Thrown when a requested database record cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
