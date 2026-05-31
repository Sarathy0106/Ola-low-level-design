package com.ola.usecase.ride;

import com.ola.domain.entity.Ride;
import com.ola.domain.entity.VehicleType;
import com.ola.domain.repository.PassengerRepository;
import com.ola.domain.repository.RideRepository;
import com.ola.domain.valueobject.Location;

import java.util.List;
import java.util.UUID;

public class RequestRideUseCase {
    private final RideRepository rideRepository;
    private final PassengerRepository passengerRepository;

    public RequestRideUseCase(RideRepository rideRepository, PassengerRepository passengerRepository) {
        this.rideRepository = rideRepository;
        this.passengerRepository = passengerRepository;
    }

    public String execute(String passengerId, Location pickup, Location dropoff, VehicleType vehicleType) {
        passengerRepository.findById(passengerId)
                .orElseThrow(() -> new IllegalArgumentException("Passenger not found: " + passengerId));

        List<Ride> activeRides = rideRepository.findActiveRideByPassengerId(passengerId);
        if (!activeRides.isEmpty()) {
            throw new IllegalStateException("Passenger already has an active ride");
        }

        String rideId = UUID.randomUUID().toString();
        Ride ride = new Ride(rideId, passengerId, pickup, dropoff, vehicleType);
        rideRepository.save(ride);
        return rideId;
    }
}
