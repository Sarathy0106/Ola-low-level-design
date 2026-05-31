package com.ola.domain.repository;

import com.ola.domain.entity.Ride;
import com.ola.domain.entity.RideStatus;

import java.util.List;
import java.util.Optional;

public interface RideRepository {
    void save(Ride ride);
    Optional<Ride> findById(String rideId);
    void update(Ride ride);
    List<Ride> findByPassengerId(String passengerId);
    List<Ride> findByDriverId(String driverId);
    List<Ride> findByStatus(RideStatus status);
    List<Ride> findActiveRideByPassengerId(String passengerId);
}
