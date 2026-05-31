package com.ola.usecase.ride;

import com.ola.domain.entity.Driver;
import com.ola.domain.entity.Ride;
import com.ola.domain.repository.DriverRepository;
import com.ola.domain.repository.RideRepository;

public class RateDriverUseCase {
    private final RideRepository rideRepository;
    private final DriverRepository driverRepository;

    public RateDriverUseCase(RideRepository rideRepository, DriverRepository driverRepository) {
        this.rideRepository = rideRepository;
        this.driverRepository = driverRepository;
    }

    public void execute(String rideId, String passengerId, double rating) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new IllegalArgumentException("Ride not found: " + rideId));

        if (!passengerId.equals(ride.getPassengerId())) {
            throw new IllegalStateException("Only the passenger of this ride can rate the driver");
        }

        Driver driver = driverRepository.findById(ride.getDriverId())
                .orElseThrow(() -> new IllegalArgumentException("Driver not found"));

        ride.rateDriver(rating);
        driver.addRating(rating);

        rideRepository.update(ride);
        driverRepository.update(driver);
    }
}
