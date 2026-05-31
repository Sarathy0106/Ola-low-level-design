package com.ola.infrastructure.kafka.event;

import java.time.Instant;

/**
 * Payment lifecycle events published to ola.payment.events topic.
 * Downstream consumers: accounting service, receipt mailer, analytics.
 */
public class PaymentEvent {
    public String eventType;
    public String paymentId;
    public String rideId;
    public String passengerId;
    public double amount;
    public String currency;
    public String paymentMethod;
    public String status;
    public String transactionId;
    public String failureReason;
    public Instant occurredAt;

    public PaymentEvent() {}

    public static PaymentEvent initiated(String paymentId, String rideId,
                                         String passengerId, double amount,
                                         String currency, String method) {
        PaymentEvent e = new PaymentEvent();
        e.eventType = "PAYMENT_INITIATED";
        e.paymentId = paymentId; e.rideId = rideId;
        e.passengerId = passengerId; e.amount = amount;
        e.currency = currency; e.paymentMethod = method;
        e.status = "PENDING";
        e.occurredAt = Instant.now();
        return e;
    }

    public static PaymentEvent success(String paymentId, String rideId,
                                       String passengerId, double amount,
                                       String currency, String method, String txnId) {
        PaymentEvent e = new PaymentEvent();
        e.eventType = "PAYMENT_SUCCESS";
        e.paymentId = paymentId; e.rideId = rideId;
        e.passengerId = passengerId; e.amount = amount;
        e.currency = currency; e.paymentMethod = method;
        e.transactionId = txnId; e.status = "SUCCESS";
        e.occurredAt = Instant.now();
        return e;
    }

    public static PaymentEvent failed(String paymentId, String rideId,
                                      String passengerId, String reason) {
        PaymentEvent e = new PaymentEvent();
        e.eventType = "PAYMENT_FAILED";
        e.paymentId = paymentId; e.rideId = rideId;
        e.passengerId = passengerId; e.failureReason = reason;
        e.status = "FAILED";
        e.occurredAt = Instant.now();
        return e;
    }

    public static PaymentEvent refunded(String paymentId, String rideId,
                                        String passengerId, double amount, String currency) {
        PaymentEvent e = new PaymentEvent();
        e.eventType = "PAYMENT_REFUNDED";
        e.paymentId = paymentId; e.rideId = rideId;
        e.passengerId = passengerId; e.amount = amount;
        e.currency = currency; e.status = "REFUNDED";
        e.occurredAt = Instant.now();
        return e;
    }
}
