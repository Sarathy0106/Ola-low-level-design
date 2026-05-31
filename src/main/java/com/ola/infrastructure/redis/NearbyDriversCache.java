package com.ola.infrastructure.redis;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Caches nearby-driver search results to avoid hammering MySQL for every
 * "show drivers" poll (mobile clients poll every 3–5 seconds).
 *
 * Key:  drivers:nearby:{lat_lon_bucket}  (rounded to 2 decimal places ≈ 1 km grid)
 * TTL:  30 seconds — stale-enough for UI, fresh-enough for routing
 *
 * Value: JSON list of driver summary maps.
 */
@Component
public class NearbyDriversCache {

    private static final String KEY_PREFIX = "drivers:nearby:";

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final long ttlSeconds;

    public NearbyDriversCache(StringRedisTemplate redis, ObjectMapper objectMapper,
                              @Value("${ola.redis.nearby-drivers-ttl-seconds:30}") long ttlSeconds) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.ttlSeconds = ttlSeconds;
    }

    public Optional<List<Map<String, Object>>> get(double lat, double lon) {
        String key = buildKey(lat, lon);
        String json = redis.opsForValue().get(key);
        if (json == null) return Optional.empty();
        try {
            List<Map<String, Object>> result = objectMapper.readValue(json, new TypeReference<>() {});
            return Optional.of(result);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public void put(double lat, double lon, List<Map<String, Object>> drivers) {
        try {
            String json = objectMapper.writeValueAsString(drivers);
            redis.opsForValue().set(buildKey(lat, lon), json, Duration.ofSeconds(ttlSeconds));
        } catch (Exception ignored) {}
    }

    public void evictArea(double lat, double lon) {
        redis.delete(buildKey(lat, lon));
    }

    private String buildKey(double lat, double lon) {
        // Round to 2 dp ≈ 1 km grid cell — all requests within ~1 km share the same cache key
        return KEY_PREFIX + Math.round(lat * 100) + "_" + Math.round(lon * 100);
    }
}
