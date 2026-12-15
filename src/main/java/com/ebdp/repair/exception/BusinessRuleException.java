package com.ebdp.repair.exception;

/**
 * Thrown when an operation violates a domain business rule
 * (for example, invalid status transition or missing service location).
 */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
