package com.ola.domain.repository;

import com.ola.domain.entity.Driver;
import com.ola.domain.entity.VehicleType;
import com.ola.domain.valueobject.Location;

import java.util.List;
import java.util.Optional;

public interface DriverRepository {
    void save(Driver driver);
    Optional<Driver> findById(String driverId);
    void update(Driver driver);
    List<Driver> findAvailableDrivers();
    List<Driver> findAvailableDriversByVehicleType(VehicleType vehicleType);
    List<Driver> findNearbyAvailableDrivers(Location location, double radiusKm);
    boolean existsByPhone(String phone);
}
