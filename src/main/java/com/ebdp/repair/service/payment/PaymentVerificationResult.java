package com.ebdp.repair.service.payment;

/**
 * Immutable server-side payment verification result.
 */
public record PaymentVerificationResult(boolean verified, String gatewayTransactionId, String message) {
}
