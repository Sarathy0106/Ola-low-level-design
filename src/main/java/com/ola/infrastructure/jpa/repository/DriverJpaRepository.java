package com.ola.infrastructure.jpa.repository;

import com.ola.domain.entity.DriverStatus;
import com.ola.domain.entity.VehicleType;
import com.ola.infrastructure.jpa.entity.DriverJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DriverJpaRepository extends JpaRepository<DriverJpaEntity, String> {
    Optional<DriverJpaEntity> findByPhone(String phone);
    boolean existsByPhone(String phone);
    List<DriverJpaEntity> findByStatus(DriverStatus status);
    List<DriverJpaEntity> findByStatusAndVehicleType(DriverStatus status, VehicleType vehicleType);
}
