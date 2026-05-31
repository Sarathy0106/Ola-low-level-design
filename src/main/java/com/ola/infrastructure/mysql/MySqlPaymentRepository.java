package com.ola.infrastructure.mysql;

import com.ola.domain.entity.Payment;
import com.ola.domain.entity.PaymentStatus;
import com.ola.domain.repository.PaymentRepository;
import com.ola.infrastructure.jpa.repository.PaymentJpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public class MySqlPaymentRepository implements PaymentRepository {

    private final PaymentJpaRepository jpa;

    public MySqlPaymentRepository(PaymentJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override @Transactional
    public void save(Payment payment) {
        jpa.save(EntityMapper.toJpa(payment));
    }

    @Override
    public Optional<Payment> findById(String paymentId) {
        return jpa.findById(paymentId).map(EntityMapper::toDomain);
    }

    @Override
    public Optional<Payment> findByRideId(String rideId) {
        return jpa.findByRideId(rideId).map(EntityMapper::toDomain);
    }

    @Override
    public List<Payment> findByPassengerId(String passengerId) {
        return jpa.findByPassengerId(passengerId).stream().map(EntityMapper::toDomain).toList();
    }

    @Override
    public List<Payment> findByStatus(PaymentStatus status) {
        return jpa.findByStatus(status).stream().map(EntityMapper::toDomain).toList();
    }

    @Override @Transactional
    public void update(Payment payment) {
        jpa.save(EntityMapper.toJpa(payment));
    }
}
