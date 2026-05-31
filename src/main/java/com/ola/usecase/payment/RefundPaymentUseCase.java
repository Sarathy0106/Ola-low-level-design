package com.ola.usecase.payment;

import com.ola.domain.entity.Payment;
import com.ola.domain.repository.PaymentGateway;
import com.ola.domain.repository.PaymentRepository;

/**
 * Refunds a successful payment — typically triggered when a ride is cancelled
 * after payment was charged, or due to a dispute.
 */
public class RefundPaymentUseCase {
    private final PaymentRepository paymentRepository;
    private final PaymentGateway paymentGateway;

    public RefundPaymentUseCase(PaymentRepository paymentRepository, PaymentGateway paymentGateway) {
        this.paymentRepository = paymentRepository;
        this.paymentGateway = paymentGateway;
    }

    public boolean execute(String paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));

        PaymentGateway.GatewayResponse response = paymentGateway.refund(
                payment.getGatewayTransactionId(),
                payment.getAmount()
        );

        if (response.success()) {
            payment.markRefunded();
            paymentRepository.update(payment);
        }

        return response.success();
    }
}
