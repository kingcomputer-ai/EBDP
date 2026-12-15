package com.ebdp.repair.service.payment;

import com.ebdp.repair.entity.PaymentTransaction;
import com.ebdp.repair.entity.enums.PaymentGatewayType;
import org.springframework.stereotype.Component;

/**
 * Clearly labeled Sandbox/Test payment gateway used only when live merchant
 * credentials are not configured. Requires an explicit verification reference.
 */
@Component
public class SandboxPaymentGateway implements PaymentGateway {

    @Override
    public PaymentGatewayType getType() {
        return PaymentGatewayType.SANDBOX;
    }

    @Override
    public boolean isConfigured() {
        return true;
    }

    @Override
    public PaymentVerificationResult verifyTransaction(PaymentTransaction transaction, String providerReference) {
        if (providerReference == null || providerReference.isBlank()) {
            return new PaymentVerificationResult(false, null,
                    "Sandbox verification failed: missing confirmation reference.");
        }
        return new PaymentVerificationResult(true,
                "SBX-" + providerReference.trim(),
                "Verified via EBDP Sandbox Test Gateway (not a live bank transfer).");
    }
}
