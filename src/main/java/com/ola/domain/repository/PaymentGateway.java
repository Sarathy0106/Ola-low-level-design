package com.ola.domain.repository;

/**
 * Port for any external payment gateway (Razorpay, Stripe, PayU, etc.).
 * The domain never imports the gateway SDK — only this interface.
 * Swap the implementation in AppConfig to change providers.
 */
public interface PaymentGateway {
    GatewayResponse charge(String paymentId, double amount, String currency,
                           String method, String methodToken);

    GatewayResponse refund(String gatewayTransactionId, double amount);

    record GatewayResponse(boolean success, String transactionId, String errorMessage) {}
}
