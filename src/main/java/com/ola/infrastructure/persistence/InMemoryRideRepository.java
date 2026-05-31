package com.ola.infrastructure.persistence;

import com.ola.domain.entity.Ride;
import com.ola.domain.entity.RideStatus;
import com.ola.domain.repository.RideRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryRideRepository implements RideRepository {
    private final Map<String, Ride> store = new ConcurrentHashMap<>();

    @Override
    public void save(Ride ride) {
        store.put(ride.getRideId(), ride);
    }

    @Override
    public Optional<Ride> findById(String rideId) {
        return Optional.ofNullable(store.get(rideId));
    }

    @Override
    public void update(Ride ride) {
        store.put(ride.getRideId(), ride);
    }

    @Override
    public List<Ride> findByPassengerId(String passengerId) {
        return store.values().stream()
                .filter(r -> passengerId.equals(r.getPassengerId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Ride> findByDriverId(String driverId) {
        return store.values().stream()
                .filter(r -> driverId.equals(r.getDriverId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Ride> findByStatus(RideStatus status) {
        return store.values().stream()
                .filter(r -> r.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public List<Ride> findActiveRideByPassengerId(String passengerId) {
        Set<RideStatus> activeStatuses = Set.of(
                RideStatus.REQUESTED, RideStatus.ACCEPTED,
                RideStatus.DRIVER_ARRIVING, RideStatus.IN_PROGRESS
        );
        return store.values().stream()
                .filter(r -> passengerId.equals(r.getPassengerId()) && activeStatuses.contains(r.getStatus()))
                .collect(Collectors.toList());
    }
}
