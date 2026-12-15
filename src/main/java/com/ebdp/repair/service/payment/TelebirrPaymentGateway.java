package com.ebdp.repair.service.payment;

import com.ebdp.repair.entity.PaymentTransaction;
import com.ebdp.repair.entity.enums.PaymentGatewayType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Telebirr merchant integration adapter.
 * Reads credentials strictly from environment variables (TELEBIRR_MERCHANT_ID, TELEBIRR_API_KEY).
 * Never fakes a successful payment when merchant credentials are absent.
 */
@Component
public class TelebirrPaymentGateway implements PaymentGateway {

    @Value("${TELEBIRR_MERCHANT_ID:}")
    private String merchantId;

    @Value("${TELEBIRR_API_KEY:}")
    private String apiKey;

    @Override
    public PaymentGatewayType getType() {
        return PaymentGatewayType.TELEBIRR;
    }

    @Override
    public boolean isConfigured() {
        return merchantId != null && !merchantId.isBlank()
                && apiKey != null && !apiKey.isBlank();
    }

    @Override
    public PaymentVerificationResult verifyTransaction(PaymentTransaction transaction, String providerReference) {
        if (!isConfigured()) {
            return new PaymentVerificationResult(false, null,
                    "Telebirr merchant credentials (TELEBIRR_MERCHANT_ID, TELEBIRR_API_KEY) are not configured. "
                            + "Use Sandbox mode for local testing.");
        }
        if (providerReference == null || providerReference.isBlank()) {
            return new PaymentVerificationResult(false, null, "Telebirr transaction reference is required.");
        }
        // When official merchant API endpoints are connected, call Telebirr QueryOrder API here.
        return new PaymentVerificationResult(false, providerReference,
                "Live Telebirr callback verification requires merchant endpoint configuration.");
    }
}
