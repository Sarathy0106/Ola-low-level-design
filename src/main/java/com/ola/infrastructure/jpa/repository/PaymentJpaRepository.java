package com.ola.infrastructure.jpa.repository;

import com.ola.domain.entity.PaymentStatus;
import com.ola.infrastructure.jpa.entity.PaymentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentJpaRepository extends JpaRepository<PaymentJpaEntity, String> {
    Optional<PaymentJpaEntity> findByRideId(String rideId);
    List<PaymentJpaEntity> findByPassengerId(String passengerId);
    List<PaymentJpaEntity> findByStatus(PaymentStatus status);
}
