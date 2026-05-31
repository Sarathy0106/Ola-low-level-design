package com.ola.infrastructure.mysql;

import com.ola.domain.entity.Passenger;
import com.ola.domain.repository.PassengerRepository;
import com.ola.infrastructure.jpa.repository.PassengerJpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public class MySqlPassengerRepository implements PassengerRepository {

    private final PassengerJpaRepository jpa;

    public MySqlPassengerRepository(PassengerJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override @Transactional
    public void save(Passenger passenger) {
        jpa.save(EntityMapper.toJpa(passenger));
    }

    @Override
    public Optional<Passenger> findById(String passengerId) {
        return jpa.findById(passengerId).map(EntityMapper::toDomain);
    }

    @Override
    public Optional<Passenger> findByPhone(String phone) {
        return jpa.findByPhone(phone).map(EntityMapper::toDomain);
    }

    @Override @Transactional
    public void update(Passenger passenger) {
        jpa.save(EntityMapper.toJpa(passenger));
    }

    @Override
    public boolean existsByPhone(String phone) {
        return jpa.existsByPhone(phone);
    }
}
