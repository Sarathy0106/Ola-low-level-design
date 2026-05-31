package com.ola.domain.entity;

import java.time.Instant;

public class Payment {
    private final String paymentId;
    private final String rideId;
    private final String passengerId;
    private final double amount;
    private final String currency;
    private final PaymentMethod paymentMethod;
    private PaymentStatus status;
    private String gatewayTransactionId;   
    private String failureReason;
    private final Instant initiatedAt;
    private Instant processedAt;
    private Instant refundedAt;

    public Payment(String paymentId, String rideId, String passengerId,
                   double amount, String currency, PaymentMethod paymentMethod) {
        this.paymentId = paymentId;
        this.rideId = rideId;
        this.passengerId = passengerId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.status = PaymentStatus.PENDING;
        this.initiatedAt = Instant.now();
    }

    public void markProcessing() {
        if (this.status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Payment must be PENDING to start processing");
        }
        this.status = PaymentStatus.PROCESSING;
    }

    public void markSuccess(String gatewayTransactionId) {
        if (this.status != PaymentStatus.PROCESSING) {
            throw new IllegalStateException("Payment must be PROCESSING to mark success");
        }
        this.gatewayTransactionId = gatewayTransactionId;
        this.status = PaymentStatus.SUCCESS;
        this.processedAt = Instant.now();
    }

    public void markFailed(String reason) {
        if (this.status != PaymentStatus.PROCESSING) {
            throw new IllegalStateException("Payment must be PROCESSING to mark failed");
        }
        this.failureReason = reason;
        this.status = PaymentStatus.FAILED;
        this.processedAt = Instant.now();
    }

    public void markRefunded() {
        if (this.status != PaymentStatus.SUCCESS) {
            throw new IllegalStateException("Only a successful payment can be refunded");
        }
        this.status = PaymentStatus.REFUNDED;
        this.refundedAt = Instant.now();
    }

    public String getPaymentId() { return paymentId; }
    public String getRideId() { return rideId; }
    public String getPassengerId() { return passengerId; }
    public double getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public PaymentStatus getStatus() { return status; }
    public String getGatewayTransactionId() { return gatewayTransactionId; }
    public String getFailureReason() { return failureReason; }
    public Instant getInitiatedAt() { return initiatedAt; }
    public Instant getProcessedAt() { return processedAt; }
    public Instant getRefundedAt() { return refundedAt; }

    /** Called only by persistence mapper. */
    public void restoreState(PaymentStatus status, String gatewayTransactionId, String failureReason,
                             Instant initiatedAt, Instant processedAt, Instant refundedAt) {
        this.status = status;
        this.gatewayTransactionId = gatewayTransactionId;
        this.failureReason = failureReason;
        this.processedAt = processedAt;
        this.refundedAt = refundedAt;
    }
}
