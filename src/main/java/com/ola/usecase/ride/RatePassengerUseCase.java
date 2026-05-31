package com.ola.usecase.ride;

import com.ola.domain.entity.Passenger;
import com.ola.domain.entity.Ride;
import com.ola.domain.repository.PassengerRepository;
import com.ola.domain.repository.RideRepository;

public class RatePassengerUseCase {
    private final RideRepository rideRepository;
    private final PassengerRepository passengerRepository;

    public RatePassengerUseCase(RideRepository rideRepository, PassengerRepository passengerRepository) {
        this.rideRepository = rideRepository;
        this.passengerRepository = passengerRepository;
    }

    public void execute(String rideId, String driverId, double rating) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new IllegalArgumentException("Ride not found: " + rideId));

        if (!driverId.equals(ride.getDriverId())) {
            throw new IllegalStateException("Only the assigned driver can rate the passenger");
        }

        Passenger passenger = passengerRepository.findById(ride.getPassengerId())
                .orElseThrow(() -> new IllegalArgumentException("Passenger not found"));

        ride.ratePassenger(rating);
        passenger.addRating(rating);

        rideRepository.update(ride);
        passengerRepository.update(passenger);
    }
}
