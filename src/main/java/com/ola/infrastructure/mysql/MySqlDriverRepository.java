package com.ola.infrastructure.mysql;

import com.ola.domain.entity.Driver;
import com.ola.domain.entity.DriverStatus;
import com.ola.domain.entity.VehicleType;
import com.ola.domain.repository.DriverRepository;
import com.ola.domain.valueobject.Location;
import com.ola.infrastructure.jpa.repository.DriverJpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public class MySqlDriverRepository implements DriverRepository {

    private final DriverJpaRepository jpa;

    public MySqlDriverRepository(DriverJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override @Transactional
    public void save(Driver driver) {
        jpa.save(EntityMapper.toJpa(driver));
    }

    @Override
    public Optional<Driver> findById(String driverId) {
        return jpa.findById(driverId).map(EntityMapper::toDomain);
    }

    @Override @Transactional
    public void update(Driver driver) {
        jpa.save(EntityMapper.toJpa(driver));
    }

    @Override
    public List<Driver> findAvailableDrivers() {
        return jpa.findByStatus(DriverStatus.AVAILABLE).stream().map(EntityMapper::toDomain).toList();
    }

    @Override
    public List<Driver> findAvailableDriversByVehicleType(VehicleType vehicleType) {
        return jpa.findByStatusAndVehicleType(DriverStatus.AVAILABLE, vehicleType)
                  .stream().map(EntityMapper::toDomain).toList();
    }

    @Override
    public List<Driver> findNearbyAvailableDrivers(Location location, double radiusKm) {
        // MySQL doesn't have geospatial index here (add ST_Distance_Sphere for production).
        // We pull available drivers and filter in Java — Redis geo-cache is the fast path.
        return jpa.findByStatus(DriverStatus.AVAILABLE).stream()
                .map(EntityMapper::toDomain)
                .filter(d -> d.getCurrentLocation() != null
                        && d.getCurrentLocation().distanceTo(location) <= radiusKm)
                .sorted((a, b) -> Double.compare(
                        a.getCurrentLocation().distanceTo(location),
                        b.getCurrentLocation().distanceTo(location)))
                .toList();
    }

    @Override
    public boolean existsByPhone(String phone) {
        return jpa.existsByPhone(phone);
    }
}
