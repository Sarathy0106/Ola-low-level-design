package com.ola.infrastructure.jpa.repository;

import com.ola.domain.entity.RideStatus;
import com.ola.infrastructure.jpa.entity.RideJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RideJpaRepository extends JpaRepository<RideJpaEntity, String> {
    List<RideJpaEntity> findByPassengerId(String passengerId);
    List<RideJpaEntity> findByDriverId(String driverId);
    List<RideJpaEntity> findByStatus(RideStatus status);
    List<RideJpaEntity> findByPassengerIdAndStatusIn(String passengerId, List<RideStatus> statuses);
}
