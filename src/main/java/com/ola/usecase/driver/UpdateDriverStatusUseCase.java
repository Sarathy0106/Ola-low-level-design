package com.ola.usecase.driver;

import com.ola.domain.entity.Driver;
import com.ola.domain.repository.DriverRepository;
import com.ola.domain.valueobject.Location;

public class UpdateDriverStatusUseCase {
    private final DriverRepository driverRepository;

    public UpdateDriverStatusUseCase(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public void goOnline(String driverId, Location location) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found: " + driverId));
        driver.goOnline(location);
        driverRepository.update(driver);
    }

    public void goOffline(String driverId) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found: " + driverId));
        driver.goOffline();
        driverRepository.update(driver);
    }
}
