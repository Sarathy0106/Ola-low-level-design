package com.ola.usecase.ride;

import com.ola.domain.entity.Driver;
import com.ola.domain.entity.VehicleType;
import com.ola.domain.repository.DriverRepository;
import com.ola.domain.valueobject.Location;

import java.util.List;

public class GetNearbyDriversUseCase {
    private final DriverRepository driverRepository;

    private static final double DEFAULT_RADIUS_KM = 5.0;

    // Ola auto: ~20 km/h avg city speed; MINI/PRIME ~30 km/h
    private static final double AVG_SPEED_KM_PER_MIN_AUTO = 20.0 / 60.0;
    private static final double AVG_SPEED_KM_PER_MIN_CAR  = 30.0 / 60.0;

    public GetNearbyDriversUseCase(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public List<NearbyDriver> execute(Location passengerLocation, VehicleType vehicleType) {
        List<Driver> candidates = driverRepository.findNearbyAvailableDrivers(passengerLocation, DEFAULT_RADIUS_KM);

        return candidates.stream()
                .filter(d -> vehicleType == null || d.getVehicleType() == vehicleType)
                .map(d -> {
                    double distanceKm = d.getCurrentLocation().distanceTo(passengerLocation);
                    double etaMinutes = estimateEta(distanceKm, d.getVehicleType());
                    return new NearbyDriver(d, distanceKm, etaMinutes);
                })
                .sorted((a, b) -> Double.compare(a.distanceKm(), b.distanceKm())) // closest first
                .toList();
    }

    private double estimateEta(double distanceKm, VehicleType type) {
        double speed = (type == VehicleType.AUTO || type == VehicleType.BIKE)
                ? AVG_SPEED_KM_PER_MIN_AUTO
                : AVG_SPEED_KM_PER_MIN_CAR;
        return distanceKm / speed; // minutes
    }

    public record NearbyDriver(Driver driver, double distanceKm, double etaMinutes) {}
}
