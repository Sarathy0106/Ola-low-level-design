package com.ola.usecase.driver;

import com.ola.domain.entity.Driver;
import com.ola.domain.repository.DriverRepository;
import com.ola.domain.valueobject.Location;

public class UpdateDriverLocationUseCase {
    private final DriverRepository driverRepository;

    public UpdateDriverLocationUseCase(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public void execute(String driverId, Location location) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found: " + driverId));
        driver.updateLocation(location);
        driverRepository.update(driver);
    }
}
