package com.ola.infrastructure.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ola.infrastructure.kafka.event.PaymentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes payment events — can be extended for:
 *   - Email/SMS receipts
 *   - Accounting ledger writes
 *   - Driver earnings updates
 *   - Fraud alerts on failed payments
 */
@Component
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);
    private final ObjectMapper objectMapper;

    public PaymentEventConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${ola.kafka.topic.payment-events}", groupId = "${spring.kafka.consumer.group-id}")
    public void onPaymentEvent(Object payload) {
        try {
            PaymentEvent event = objectMapper.convertValue(payload, PaymentEvent.class);
            log.info("[PAYMENT-EVENT] type={} paymentId={} amount={} {} status={}",
                    event.eventType, event.paymentId, event.amount, event.currency, event.status);

            switch (event.eventType) {
                case "PAYMENT_INITIATED" -> log.info("  → Payment initiated for ride {}", event.rideId);
                case "PAYMENT_SUCCESS"   -> handleSuccess(event);
                case "PAYMENT_FAILED"    -> handleFailed(event);
                case "PAYMENT_REFUNDED"  -> handleRefund(event);
                default -> log.warn("Unknown payment event type: {}", event.eventType);
            }
        } catch (Exception e) {
            log.error("Failed to process payment event", e);
        }
    }

    private void handleSuccess(PaymentEvent event) {
        // TODO: send receipt email/SMS, update driver earnings
        log.info("  → Payment SUCCESS txn={} for passenger {}", event.transactionId, event.passengerId);
    }

    private void handleFailed(PaymentEvent event) {
        // TODO: alert passenger to retry, escalate if repeated failures
        log.warn("  → Payment FAILED for ride {} reason={}", event.rideId, event.failureReason);
    }

    private void handleRefund(PaymentEvent event) {
        // TODO: send refund confirmation, update accounting
        log.info("  → Refund processed {} {} for passenger {}", event.amount, event.currency, event.passengerId);
    }
}
