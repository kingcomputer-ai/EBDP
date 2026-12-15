package com.ebdp.repair.service.payment;

import com.ebdp.repair.entity.PaymentTransaction;
import com.ebdp.repair.entity.enums.PaymentGatewayType;

/**
 * Abstraction for payment providers (Sandbox, Telebirr, CBE Birr).
 */
public interface PaymentGateway {

    PaymentGatewayType getType();

    boolean isConfigured();

    /**
     * Verifies a payment transaction server-side with the provider.
     */
    PaymentVerificationResult verifyTransaction(PaymentTransaction transaction, String providerReference);
}
