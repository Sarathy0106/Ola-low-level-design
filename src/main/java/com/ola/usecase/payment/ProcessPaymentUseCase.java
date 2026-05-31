package com.ola.usecase.payment;

import com.ola.domain.entity.Payment;
import com.ola.domain.repository.PaymentGateway;
import com.ola.domain.repository.PaymentRepository;

/**
 * Calls the payment gateway and updates payment status.
 * methodToken is the card token / UPI VPA / wallet token from the client SDK.
 * For CASH, pass an empty string — the gateway stub handles it.
 */
public class ProcessPaymentUseCase {
    private final PaymentRepository paymentRepository;
    private final PaymentGateway paymentGateway;

    public ProcessPaymentUseCase(PaymentRepository paymentRepository, PaymentGateway paymentGateway) {
        this.paymentRepository = paymentRepository;
        this.paymentGateway = paymentGateway;
    }

    public PaymentResult execute(String paymentId, String methodToken) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));

        payment.markProcessing();
        paymentRepository.update(payment);

        PaymentGateway.GatewayResponse response = paymentGateway.charge(
                payment.getPaymentId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getPaymentMethod().name(),
                methodToken
        );

        if (response.success()) {
            payment.markSuccess(response.transactionId());
        } else {
            payment.markFailed(response.errorMessage());
        }

        paymentRepository.update(payment);
        return new PaymentResult(response.success(), payment.getGatewayTransactionId(),
                payment.getFailureReason(), payment.getAmount(), payment.getCurrency());
    }

    public record PaymentResult(boolean success, String transactionId, String failureReason,
                                double amount, String currency) {}
}
