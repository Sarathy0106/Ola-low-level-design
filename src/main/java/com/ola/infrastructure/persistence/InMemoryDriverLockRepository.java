package com.ola.infrastructure.persistence;

import com.ola.domain.repository.DriverLockRepository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory lock using ConcurrentHashMap.putIfAbsent — atomic with no
 * explicit synchronization. Replace with a DB advisory lock or Redis SETNX
 * when you wire in a real database.
 *
 * Race scenario: passenger A and passenger B both see driver D as AVAILABLE
 * and call tryLock(D, rideA) and tryLock(D, rideB) simultaneously.
 * putIfAbsent is a single CAS — exactly one caller inserts and gets null back
 * (winner), the other gets the existing value back (loser). The loser must
 * pick a different driver.
 */
public class InMemoryDriverLockRepository implements DriverLockRepository {
    // driverId -> rideId that holds the lock
    private final ConcurrentHashMap<String, String> locks = new ConcurrentHashMap<>();

    @Override
    public boolean tryLock(String driverId, String rideId) {
        return locks.putIfAbsent(driverId, rideId) == null;
    }

    @Override
    public void release(String driverId) {
        locks.remove(driverId);
    }

    @Override
    public Optional<String> getLockedByRideId(String driverId) {
        return Optional.ofNullable(locks.get(driverId));
    }
}
