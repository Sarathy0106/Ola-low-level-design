package com.ola.usecase.passenger;

import com.ola.domain.entity.Passenger;
import com.ola.domain.repository.PassengerRepository;

import java.util.UUID;

public class RegisterPassengerUseCase {
    private final PassengerRepository passengerRepository;

    public RegisterPassengerUseCase(PassengerRepository passengerRepository) {
        this.passengerRepository = passengerRepository;
    }

    public String execute(String name, String phone, String email) {
        if (passengerRepository.existsByPhone(phone)) {
            throw new IllegalArgumentException("Passenger already registered with phone: " + phone);
        }

        String passengerId = UUID.randomUUID().toString();
        Passenger passenger = new Passenger(passengerId, name, phone, email);
        passengerRepository.save(passenger);
        return passengerId;
    }
}
