package com.ola.domain.repository;

import com.ola.domain.entity.Passenger;

import java.util.Optional;

public interface PassengerRepository {
    void save(Passenger passenger);
    Optional<Passenger> findById(String passengerId);
    Optional<Passenger> findByPhone(String phone);
    void update(Passenger passenger);
    boolean existsByPhone(String phone);
}
