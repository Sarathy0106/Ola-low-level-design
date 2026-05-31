package com.ola.usecase.payment;

import com.ola.domain.entity.Payment;
import com.ola.domain.repository.PaymentRepository;

import java.util.List;

public class GetPaymentUseCase {
    private final PaymentRepository paymentRepository;

    public GetPaymentUseCase(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment getByPaymentId(String paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));
    }

    public Payment getByRideId(String rideId) {
        return paymentRepository.findByRideId(rideId)
                .orElseThrow(() -> new IllegalArgumentException("No payment found for ride: " + rideId));
    }

    public List<Payment> getByPassengerId(String passengerId) {
        return paymentRepository.findByPassengerId(passengerId);
    }
}
