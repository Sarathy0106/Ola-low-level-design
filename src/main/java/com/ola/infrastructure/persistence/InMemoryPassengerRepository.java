package com.ola.infrastructure.persistence;

import com.ola.domain.entity.Passenger;
import com.ola.domain.repository.PassengerRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryPassengerRepository implements PassengerRepository {
    private final Map<String, Passenger> store = new ConcurrentHashMap<>();

    @Override
    public void save(Passenger passenger) {
        store.put(passenger.getPassengerId(), passenger);
    }

    @Override
    public Optional<Passenger> findById(String passengerId) {
        return Optional.ofNullable(store.get(passengerId));
    }

    @Override
    public Optional<Passenger> findByPhone(String phone) {
        return store.values().stream().filter(p -> p.getPhone().equals(phone)).findFirst();
    }

    @Override
    public void update(Passenger passenger) {
        store.put(passenger.getPassengerId(), passenger);
    }

    @Override
    public boolean existsByPhone(String phone) {
        return store.values().stream().anyMatch(p -> p.getPhone().equals(phone));
    }
}
