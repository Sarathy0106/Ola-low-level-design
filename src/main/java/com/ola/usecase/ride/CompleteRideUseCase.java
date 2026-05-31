package com.ola.usecase.ride;

import com.ola.domain.entity.Driver;
import com.ola.domain.entity.Ride;
import com.ola.domain.repository.DriverLockRepository;
import com.ola.domain.repository.DriverRepository;
import com.ola.domain.repository.RideRepository;
import com.ola.domain.valueobject.Fare;

public class CompleteRideUseCase {
    private final RideRepository rideRepository;
    private final DriverRepository driverRepository;
    private final DriverLockRepository driverLockRepository;
    private final CalculateFareUseCase calculateFareUseCase;

    public CompleteRideUseCase(RideRepository rideRepository,
                               DriverRepository driverRepository,
                               DriverLockRepository driverLockRepository,
                               CalculateFareUseCase calculateFareUseCase) {
        this.rideRepository = rideRepository;
        this.driverRepository = driverRepository;
        this.driverLockRepository = driverLockRepository;
        this.calculateFareUseCase = calculateFareUseCase;
    }

    public Fare execute(String rideId, String driverId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new IllegalArgumentException("Ride not found: " + rideId));

        if (!driverId.equals(ride.getDriverId())) {
            throw new IllegalStateException("Only the assigned driver can complete this ride");
        }

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found: " + driverId));

        Fare fare = calculateFareUseCase.execute(ride.getDistanceKm(), ride.getVehicleType());
        ride.completeRide(fare);
        driver.endTrip();

        rideRepository.update(ride);
        driverRepository.update(driver);
        driverLockRepository.release(driverId); // driver is now free to accept new rides
        return fare;
    }
}
