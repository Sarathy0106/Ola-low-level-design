package com.ola.infrastructure.redis;

import com.ola.domain.repository.DriverLockRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.Optional;

/**
 * Redis-backed distributed driver lock using SET NX EX (atomic).
 *
 * Key:   driver:lock:{driverId}
 * Value: rideId that holds the lock
 * TTL:   30 min safety-net (auto-released even if the app crashes mid-trip)
 *
 * This works across multiple app instances — a plain ConcurrentHashMap would not.
 */
public class RedisDriverLockRepository implements DriverLockRepository {

    private static final String KEY_PREFIX = "driver:lock:";

    private final StringRedisTemplate redis;
    private final long ttlSeconds;

    public RedisDriverLockRepository(StringRedisTemplate redis,
                                     @Value("${ola.redis.driver-lock-ttl-seconds:1800}") long ttlSeconds) {
        this.redis = redis;
        this.ttlSeconds = ttlSeconds;
    }

    @Override
    public boolean tryLock(String driverId, String rideId) {
        // SET key value NX EX ttl — atomic, returns true only if key did not exist
        Boolean set = redis.opsForValue()
                .setIfAbsent(KEY_PREFIX + driverId, rideId, Duration.ofSeconds(ttlSeconds));
        return Boolean.TRUE.equals(set);
    }

    @Override
    public void release(String driverId) {
        redis.delete(KEY_PREFIX + driverId);
    }

    @Override
    public Optional<String> getLockedByRideId(String driverId) {
        return Optional.ofNullable(redis.opsForValue().get(KEY_PREFIX + driverId));
    }
}
