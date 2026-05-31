package com.ola.domain.repository;

import com.ola.domain.entity.Payment;
import com.ola.domain.entity.PaymentStatus;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository {
    void save(Payment payment);
    Optional<Payment> findById(String paymentId);
    Optional<Payment> findByRideId(String rideId);
    List<Payment> findByPassengerId(String passengerId);
    List<Payment> findByStatus(PaymentStatus status);
    void update(Payment payment);
}
