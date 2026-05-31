package com.ola.config;

import com.ola.domain.repository.DriverLockRepository;
import com.ola.infrastructure.redis.RedisDriverLockRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class RedisConfig {

    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory cf) {
        return new StringRedisTemplate(cf);
    }

    @Bean
    public DriverLockRepository driverLockRepository(
            StringRedisTemplate redis,
            @Value("${ola.redis.driver-lock-ttl-seconds:1800}") long ttl) {
        return new RedisDriverLockRepository(redis, ttl);
    }
}
