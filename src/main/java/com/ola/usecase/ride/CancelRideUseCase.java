package com.ola.usecase.ride;

import com.ola.domain.entity.Ride;
import com.ola.domain.repository.DriverLockRepository;
import com.ola.domain.repository.DriverRepository;
import com.ola.domain.repository.RideRepository;

public class CancelRideUseCase {
    private final RideRepository rideRepository;
    private final DriverRepository driverRepository;
    private final DriverLockRepository driverLockRepository;

    public CancelRideUseCase(RideRepository rideRepository,
                             DriverRepository driverRepository,
                             DriverLockRepository driverLockRepository) {
        this.rideRepository = rideRepository;
        this.driverRepository = driverRepository;
        this.driverLockRepository = driverLockRepository;
    }

    public void execute(String rideId, String requesterId, String reason) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new IllegalArgumentException("Ride not found: " + rideId));

        boolean isPassenger = requesterId.equals(ride.getPassengerId());
        boolean isDriver = requesterId.equals(ride.getDriverId());

        if (!isPassenger && !isDriver) {
            throw new IllegalStateException("Only the passenger or assigned driver can cancel this ride");
        }

        String driverId = ride.getDriverId();
        ride.cancel(reason);
        rideRepository.update(ride);

        if (driverId != null) {
            driverRepository.findById(driverId).ifPresent(driver -> {
                driver.endTrip();
                driverRepository.update(driver);
            });
            driverLockRepository.release(driverId); // driver is now free for new rides
        }
    }
}
