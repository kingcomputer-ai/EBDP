package com.ebdp.repair.service.payment;

import com.ebdp.repair.entity.PaymentTransaction;
import com.ebdp.repair.entity.enums.PaymentGatewayType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * CBE Birr merchant integration adapter.
 * Reads credentials strictly from environment variables (CBE_BIRR_MERCHANT_ID, CBE_BIRR_API_KEY).
 */
@Component
public class CbeBirrPaymentGateway implements PaymentGateway {

    @Value("${CBE_BIRR_MERCHANT_ID:}")
    private String merchantId;

    @Value("${CBE_BIRR_API_KEY:}")
    private String apiKey;

    @Override
    public PaymentGatewayType getType() {
        return PaymentGatewayType.CBE_BIRR;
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
                    "CBE Birr merchant credentials (CBE_BIRR_MERCHANT_ID, CBE_BIRR_API_KEY) are not configured. "
                            + "Use Sandbox mode for local testing.");
        }
        if (providerReference == null || providerReference.isBlank()) {
            return new PaymentVerificationResult(false, null, "CBE Birr transaction reference is required.");
        }
        return new PaymentVerificationResult(false, providerReference,
                "Live CBE Birr verification requires merchant endpoint configuration.");
    }
}
