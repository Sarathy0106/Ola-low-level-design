package com.ola.usecase.ride;

import com.ola.domain.entity.VehicleType;
import com.ola.domain.valueobject.Fare;

public class CalculateFareUseCase {

    private static final double SURGE_MULTIPLIER = 1.0;

    public Fare execute(double distanceKm, VehicleType vehicleType) {
        double baseFare = getBaseFare(vehicleType);
        double ratePerKm = getRatePerKm(vehicleType);
        double distanceFare = distanceKm * ratePerKm;
        double surgeFare = (baseFare + distanceFare) * (SURGE_MULTIPLIER - 1.0);
        return new Fare(baseFare, distanceFare, surgeFare, "INR");
    }

    private double getBaseFare(VehicleType vehicleType) {
        return switch (vehicleType) {
            case BIKE -> 10.0;
            case AUTO -> 25.0;
            case MINI -> 40.0;
            case PRIME -> 60.0;
            case SUV -> 100.0;
        };
    }

    private double getRatePerKm(VehicleType vehicleType) {
        return switch (vehicleType) {
            case BIKE -> 4.0;
            case AUTO -> 8.0;
            case MINI -> 12.0;
            case PRIME -> 16.0;
            case SUV -> 22.0;
        };
    }
}
