package com.ola.usecase.driver;

import com.ola.domain.entity.Driver;
import com.ola.domain.entity.VehicleType;
import com.ola.domain.repository.DriverRepository;

import java.util.UUID;

public class RegisterDriverUseCase {
    private final DriverRepository driverRepository;

    public RegisterDriverUseCase(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public String execute(String name, String phone, String email,
                          String vehicleNumber, String vehicleModel, VehicleType vehicleType) {
        if (driverRepository.existsByPhone(phone)) {
            throw new IllegalArgumentException("Driver already registered with phone: " + phone);
        }

        String driverId = UUID.randomUUID().toString();
        Driver driver = new Driver(driverId, name, phone, email, vehicleNumber, vehicleModel, vehicleType);
        driverRepository.save(driver);
        return driverId;
    }
}
