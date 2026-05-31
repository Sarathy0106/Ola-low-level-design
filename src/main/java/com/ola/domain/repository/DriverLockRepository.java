package com.ola.domain.repository;

import java.util.Optional;

/**
 * Atomic lock on a driver. tryLock must succeed for exactly one caller
 * even when multiple threads race simultaneously — the implementation
 * must guarantee this (CAS in-memory, SELECT FOR UPDATE in SQL, etc.).
 */
public interface DriverLockRepository {
    /** Returns true only for the winner of the race. */
    boolean tryLock(String driverId, String rideId);

    void release(String driverId);

    Optional<String> getLockedByRideId(String driverId);
}
