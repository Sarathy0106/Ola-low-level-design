package com.ola.usecase.ride;

import com.ola.domain.entity.Ride;
import com.ola.domain.repository.RideRepository;

public class StartRideUseCase {
    private final RideRepository rideRepository;

    public StartRideUseCase(RideRepository rideRepository) {
        this.rideRepository = rideRepository;
    }

    public void execute(String rideId, String driverId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new IllegalArgumentException("Ride not found: " + rideId));

        if (!driverId.equals(ride.getDriverId())) {
            throw new IllegalStateException("Only the assigned driver can start this ride");
        }

        ride.startRide();
        rideRepository.update(ride);
    }
}
