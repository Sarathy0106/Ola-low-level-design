package com.ola.controller;

import com.ola.domain.entity.Payment;
import com.ola.domain.entity.PaymentMethod;
import com.ola.infrastructure.kafka.event.PaymentEvent;
import com.ola.infrastructure.kafka.publisher.PaymentEventPublisher;
import com.ola.usecase.payment.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final InitiatePaymentUseCase initiatePaymentUseCase;
    private final ProcessPaymentUseCase processPaymentUseCase;
    private final RefundPaymentUseCase refundPaymentUseCase;
    private final GetPaymentUseCase getPaymentUseCase;
    private final PaymentEventPublisher paymentEventPublisher;

    public PaymentController(InitiatePaymentUseCase initiatePaymentUseCase,
                             ProcessPaymentUseCase processPaymentUseCase,
                             RefundPaymentUseCase refundPaymentUseCase,
                             GetPaymentUseCase getPaymentUseCase,
                             PaymentEventPublisher paymentEventPublisher) {
        this.initiatePaymentUseCase = initiatePaymentUseCase;
        this.processPaymentUseCase = processPaymentUseCase;
        this.refundPaymentUseCase = refundPaymentUseCase;
        this.getPaymentUseCase = getPaymentUseCase;
        this.paymentEventPublisher = paymentEventPublisher;
    }

    @PostMapping("/initiate")
    public ResponseEntity<Map<String, String>> initiate(@RequestBody Map<String, String> request) {
        String rideId = request.get("rideId");
        PaymentMethod method = PaymentMethod.valueOf(request.get("paymentMethod"));
        String paymentId = initiatePaymentUseCase.execute(rideId, method);

        Payment p = getPaymentUseCase.getByPaymentId(paymentId);
        paymentEventPublisher.publish(PaymentEvent.initiated(paymentId, rideId,
                p.getPassengerId(), p.getAmount(), p.getCurrency(), method.name()));

        return ResponseEntity.ok(Map.of("paymentId", paymentId, "status", "PENDING",
                "message", "Payment initiated. Call /process to charge."));
    }

    @PostMapping("/{paymentId}/process")
    public ResponseEntity<Map<String, Object>> process(@PathVariable String paymentId,
                                                       @RequestBody Map<String, String> request) {
        String methodToken = request.getOrDefault("methodToken", "");
        ProcessPaymentUseCase.PaymentResult result = processPaymentUseCase.execute(paymentId, methodToken);

        Payment p = getPaymentUseCase.getByPaymentId(paymentId);
        if (result.success()) {
            paymentEventPublisher.publish(PaymentEvent.success(paymentId, p.getRideId(),
                    p.getPassengerId(), result.amount(), result.currency(),
                    p.getPaymentMethod().name(), result.transactionId()));
            return ResponseEntity.ok(Map.of(
                    "status", "SUCCESS",
                    "transactionId", result.transactionId(),
                    "amount", result.amount(),
                    "currency", result.currency()
            ));
        }
        paymentEventPublisher.publish(PaymentEvent.failed(paymentId, p.getRideId(),
                p.getPassengerId(), result.failureReason()));
        return ResponseEntity.badRequest().body(Map.of(
                "status", "FAILED",
                "reason", result.failureReason() != null ? result.failureReason() : "Unknown"
        ));
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<Map<String, String>> refund(@PathVariable String paymentId) {
        Payment p = getPaymentUseCase.getByPaymentId(paymentId);
        boolean ok = refundPaymentUseCase.execute(paymentId);
        if (ok) {
            paymentEventPublisher.publish(PaymentEvent.refunded(paymentId, p.getRideId(),
                    p.getPassengerId(), p.getAmount(), p.getCurrency()));
            return ResponseEntity.ok(Map.of("status", "REFUNDED", "message", "Refund processed"));
        }
        return ResponseEntity.badRequest().body(Map.of("status", "FAILED", "message", "Refund failed"));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<Map<String, Object>> getPayment(@PathVariable String paymentId) {
        return ResponseEntity.ok(toMap(getPaymentUseCase.getByPaymentId(paymentId)));
    }

    @GetMapping("/ride/{rideId}")
    public ResponseEntity<Map<String, Object>> getByRide(@PathVariable String rideId) {
        return ResponseEntity.ok(toMap(getPaymentUseCase.getByRideId(rideId)));
    }

    @GetMapping("/passenger/{passengerId}")
    public ResponseEntity<List<Map<String, Object>>> getByPassenger(@PathVariable String passengerId) {
        return ResponseEntity.ok(getPaymentUseCase.getByPassengerId(passengerId)
                .stream().map(this::toMap).toList());
    }

    private Map<String, Object> toMap(Payment p) {
        return Map.of(
                "paymentId", p.getPaymentId(),
                "rideId", p.getRideId(),
                "passengerId", p.getPassengerId(),
                "amount", p.getAmount(),
                "currency", p.getCurrency(),
                "paymentMethod", p.getPaymentMethod().name(),
                "status", p.getStatus().name(),
                "transactionId", p.getGatewayTransactionId() != null ? p.getGatewayTransactionId() : ""
        );
    }
}
