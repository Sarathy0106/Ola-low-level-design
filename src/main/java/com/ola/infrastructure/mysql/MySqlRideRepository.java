package com.ola.infrastructure.mysql;

import com.ola.domain.entity.Ride;
import com.ola.domain.entity.RideStatus;
import com.ola.domain.repository.RideRepository;
import com.ola.infrastructure.jpa.repository.RideJpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public class MySqlRideRepository implements RideRepository {

    private final RideJpaRepository jpa;

    public MySqlRideRepository(RideJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override @Transactional
    public void save(Ride ride) {
        jpa.save(EntityMapper.toJpa(ride));
    }

    @Override
    public Optional<Ride> findById(String rideId) {
        return jpa.findById(rideId).map(EntityMapper::toDomain);
    }

    @Override @Transactional
    public void update(Ride ride) {
        jpa.save(EntityMapper.toJpa(ride));
    }

    @Override
    public List<Ride> findByPassengerId(String passengerId) {
        return jpa.findByPassengerId(passengerId).stream().map(EntityMapper::toDomain).toList();
    }

    @Override
    public List<Ride> findByDriverId(String driverId) {
        return jpa.findByDriverId(driverId).stream().map(EntityMapper::toDomain).toList();
    }

    @Override
    public List<Ride> findByStatus(RideStatus status) {
        return jpa.findByStatus(status).stream().map(EntityMapper::toDomain).toList();
    }

    @Override
    public List<Ride> findActiveRideByPassengerId(String passengerId) {
        List<RideStatus> active = List.of(
                RideStatus.REQUESTED, RideStatus.ACCEPTED,
                RideStatus.DRIVER_ARRIVING, RideStatus.IN_PROGRESS);
        return jpa.findByPassengerIdAndStatusIn(passengerId, active)
                  .stream().map(EntityMapper::toDomain).toList();
    }
}
