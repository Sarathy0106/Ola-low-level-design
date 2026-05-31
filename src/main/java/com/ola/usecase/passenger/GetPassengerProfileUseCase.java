package com.ola.usecase.passenger;

import com.ola.domain.entity.Passenger;
import com.ola.domain.repository.PassengerRepository;

public class GetPassengerProfileUseCase {
    private final PassengerRepository passengerRepository;

    public GetPassengerProfileUseCase(PassengerRepository passengerRepository) {
        this.passengerRepository = passengerRepository;
    }

    public Passenger execute(String passengerId) {
        return passengerRepository.findById(passengerId)
                .orElseThrow(() -> new IllegalArgumentException("Passenger not found: " + passengerId));
    }
}
