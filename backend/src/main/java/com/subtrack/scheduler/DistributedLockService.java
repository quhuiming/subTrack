package com.subtrack.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class DistributedLockService {
    private final StringRedisTemplate redisTemplate;

    public boolean runWithDailyLock(String keyPrefix, LocalDate date, Runnable action) {
        String key = keyPrefix + ":" + date;
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(key, "1", Duration.ofHours(2));
        if (!Boolean.TRUE.equals(locked)) {
            return false;
        }
        action.run();
        return true;
    }
}
