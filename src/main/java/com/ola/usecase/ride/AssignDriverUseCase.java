package com.ola.usecase.ride;

import com.ola.domain.entity.Driver;
import com.ola.domain.entity.Ride;
import com.ola.domain.repository.DriverLockRepository;
import com.ola.domain.repository.DriverRepository;
import com.ola.domain.repository.RideRepository;

/**
 * Race-condition-safe driver assignment.
 *
 * Problem: passengers A and B both fetch the same available driver D.
 * Without a lock, both can read "AVAILABLE" and assign — driver ends up
 * with two rides.
 *
 * Solution: tryLock(driverId, rideId) is a single atomic CAS.
 * Only one caller succeeds. The loser gets false and must retry with
 * a different driver. The lock is released on cancel or complete.
 *
 * Flow:
 *   1. Validate ride + driver eligibility (fast path, no lock yet)
 *   2. tryLock — if lost, return DRIVER_TAKEN immediately
 *   3. Re-validate driver is still AVAILABLE (state could have changed
 *      between step 1 and step 2 in another thread that won the lock
 *      for a different ride)
 *   4. Commit: assignDriver on entity, startTrip on driver, persist both
 *   5. On any failure after lock acquired: release the lock
 */
public class AssignDriverUseCase {
    private final RideRepository rideRepository;
    private final DriverRepository driverRepository;
    private final DriverLockRepository driverLockRepository;

    public AssignDriverUseCase(RideRepository rideRepository,
                               DriverRepository driverRepository,
                               DriverLockRepository driverLockRepository) {
        this.rideRepository = rideRepository;
        this.driverRepository = driverRepository;
        this.driverLockRepository = driverLockRepository;
    }

    public AssignResult execute(String rideId, String driverId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new IllegalArgumentException("Ride not found: " + rideId));

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found: " + driverId));

        if (driver.getVehicleType() != ride.getVehicleType()) {
            return AssignResult.VEHICLE_TYPE_MISMATCH;
        }

        // --- atomic lock acquisition ---
        boolean locked = driverLockRepository.tryLock(driverId, rideId);
        if (!locked) {
            return AssignResult.DRIVER_TAKEN; // another ride already holds this driver
        }

        try {
            // Re-fetch driver state after winning the lock: a concurrent winner
            // on a different ride may have changed status between our first read
            // and lock acquisition.
            driver = driverRepository.findById(driverId)
                    .orElseThrow(() -> new IllegalArgumentException("Driver not found: " + driverId));

            if (!driver.isAvailable()) {
                return AssignResult.DRIVER_NOT_AVAILABLE;
            }

            ride.assignDriver(driverId);
            driver.startTrip();

            rideRepository.update(ride);
            driverRepository.update(driver);
            return AssignResult.SUCCESS;

        } catch (Exception e) {
            // roll back the lock so driver remains bookable
            driverLockRepository.release(driverId);
            throw e;
        }
        // Note: lock is NOT released on SUCCESS — it stays until ride is
        // completed or cancelled (those use cases call release).
    }

    public enum AssignResult {
        SUCCESS,
        DRIVER_TAKEN,
        DRIVER_NOT_AVAILABLE,
        VEHICLE_TYPE_MISMATCH
    }
}
