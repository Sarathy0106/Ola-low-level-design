package com.ola.usecase.ride;

import com.ola.domain.entity.Ride;
import com.ola.domain.repository.RideRepository;

public class GetRideStatusUseCase {
    private final RideRepository rideRepository;

    public GetRideStatusUseCase(RideRepository rideRepository) {
        this.rideRepository = rideRepository;
    }

    public Ride execute(String rideId) {
        return rideRepository.findById(rideId)
                .orElseThrow(() -> new IllegalArgumentException("Ride not found: " + rideId));
    }
}
