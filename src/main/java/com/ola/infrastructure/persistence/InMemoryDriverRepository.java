package com.ola.infrastructure.persistence;

import com.ola.domain.entity.Driver;
import com.ola.domain.entity.VehicleType;
import com.ola.domain.repository.DriverRepository;
import com.ola.domain.valueobject.Location;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryDriverRepository implements DriverRepository {
    private final Map<String, Driver> store = new ConcurrentHashMap<>();

    @Override
    public void save(Driver driver) {
        store.put(driver.getDriverId(), driver);
    }

    @Override
    public Optional<Driver> findById(String driverId) {
        return Optional.ofNullable(store.get(driverId));
    }

    @Override
    public void update(Driver driver) {
        store.put(driver.getDriverId(), driver);
    }

    @Override
    public List<Driver> findAvailableDrivers() {
        return store.values().stream()
                .filter(Driver::isAvailable)
                .collect(Collectors.toList());
    }

    @Override
    public List<Driver> findAvailableDriversByVehicleType(VehicleType vehicleType) {
        return store.values().stream()
                .filter(d -> d.isAvailable() && d.getVehicleType() == vehicleType)
                .collect(Collectors.toList());
    }

    @Override
    public List<Driver> findNearbyAvailableDrivers(Location location, double radiusKm) {
        return store.values().stream()
                .filter(d -> d.isAvailable() && d.getCurrentLocation() != null)
                .filter(d -> d.getCurrentLocation().distanceTo(location) <= radiusKm)
                .sorted((a, b) -> Double.compare(
                        a.getCurrentLocation().distanceTo(location),
                        b.getCurrentLocation().distanceTo(location)
                ))
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByPhone(String phone) {
        return store.values().stream().anyMatch(d -> d.getPhone().equals(phone));
    }
}
