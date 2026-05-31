package com.ola.infrastructure.persistence;

import com.ola.domain.entity.Payment;
import com.ola.domain.entity.PaymentStatus;
import com.ola.domain.repository.PaymentRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryPaymentRepository implements PaymentRepository {
    private final Map<String, Payment> store = new ConcurrentHashMap<>();

    @Override
    public void save(Payment payment) {
        store.put(payment.getPaymentId(), payment);
    }

    @Override
    public Optional<Payment> findById(String paymentId) {
        return Optional.ofNullable(store.get(paymentId));
    }

    @Override
    public Optional<Payment> findByRideId(String rideId) {
        return store.values().stream().filter(p -> p.getRideId().equals(rideId)).findFirst();
    }

    @Override
    public List<Payment> findByPassengerId(String passengerId) {
        return store.values().stream()
                .filter(p -> p.getPassengerId().equals(passengerId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Payment> findByStatus(PaymentStatus status) {
        return store.values().stream()
                .filter(p -> p.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public void update(Payment payment) {
        store.put(payment.getPaymentId(), payment);
    }
}
