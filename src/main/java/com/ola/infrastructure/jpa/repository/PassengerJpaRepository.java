package com.ola.infrastructure.jpa.repository;

import com.ola.infrastructure.jpa.entity.PassengerJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PassengerJpaRepository extends JpaRepository<PassengerJpaEntity, String> {
    Optional<PassengerJpaEntity> findByPhone(String phone);
    boolean existsByPhone(String phone);
}
