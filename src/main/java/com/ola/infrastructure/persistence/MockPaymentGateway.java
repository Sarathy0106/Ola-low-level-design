package com.ola.infrastructure.persistence;

import com.ola.domain.repository.PaymentGateway;

import java.util.UUID;

/**
 * Stub gateway — replace this bean with a real Razorpay/Stripe adapter.
 * Cash payments always succeed (no gateway call needed).
 * All other methods simulate a successful charge for now.
 */
public class MockPaymentGateway implements PaymentGateway {

    @Override
    public GatewayResponse charge(String paymentId, double amount, String currency,
                                  String method, String methodToken) {
        if ("CASH".equals(method)) {
            return new GatewayResponse(true, "CASH-" + paymentId, null);
        }
        // TODO: replace with real gateway SDK call
        String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new GatewayResponse(true, txnId, null);
    }

    @Override
    public GatewayResponse refund(String gatewayTransactionId, double amount) {
        return new GatewayResponse(true, "REFUND-" + gatewayTransactionId, null);
    }
}
