package com.ola.infrastructure.redis;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

/**
 * Caches ride status string in Redis to avoid hot-path DB reads.
 * Key:  ride:status:{rideId}
 * TTL:  5 minutes (refreshed on every status change)
 *
 * Usage: controllers write to cache after any use-case that changes ride status.
 */
@Component
public class RideStatusCache {

    private static final String KEY_PREFIX = "ride:status:";

    private final StringRedisTemplate redis;
    private final long ttlSeconds;

    public RideStatusCache(StringRedisTemplate redis,
                           @Value("${ola.redis.ride-status-ttl-seconds:300}") long ttlSeconds) {
        this.redis = redis;
        this.ttlSeconds = ttlSeconds;
    }

    public void put(String rideId, String status) {
        redis.opsForValue().set(KEY_PREFIX + rideId, status, Duration.ofSeconds(ttlSeconds));
    }

    public Optional<String> get(String rideId) {
        return Optional.ofNullable(redis.opsForValue().get(KEY_PREFIX + rideId));
    }

    public void evict(String rideId) {
        redis.delete(KEY_PREFIX + rideId);
    }
}
