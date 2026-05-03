package com.novel.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class DistributedLockUtil {

    private static final String LOCK_LUA_SCRIPT =
            "if redis.call('GET', KEYS[1]) == ARGV[1] then " +
            "    return redis.call('DEL', KEYS[1]) " +
            "else " +
            "    return 0 " +
            "end";

    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT;

    static {
        UNLOCK_SCRIPT = new DefaultRedisScript<>(LOCK_LUA_SCRIPT, Long.class);
    }

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    public String tryLock(String lockKey, long waitTime, long leaseTime, TimeUnit unit) {
        if (redisTemplate == null) {
            log.warn("Redis不可用，分布式锁降级为无锁模式");
            return UUID.randomUUID().toString();
        }

        String lockValue = UUID.randomUUID().toString();
        long waitMillis = unit.toMillis(waitTime);
        long leaseMillis = unit.toMillis(leaseTime);
        long start = System.currentTimeMillis();

        while (true) {
            Boolean acquired = redisTemplate.opsForValue()
                    .setIfAbsent(lockKey, lockValue, leaseMillis, TimeUnit.MILLISECONDS);
            if (Boolean.TRUE.equals(acquired)) {
                return lockValue;
            }

            long elapsed = System.currentTimeMillis() - start;
            if (elapsed >= waitMillis) {
                return null;
            }

            try {
                Thread.sleep(Math.min(50, waitMillis - elapsed));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
    }

    public boolean unlock(String lockKey, String lockValue) {
        if (redisTemplate == null || lockValue == null) {
            return true;
        }

        try {
            Long result = redisTemplate.execute(
                    UNLOCK_SCRIPT,
                    Collections.singletonList(lockKey),
                    lockValue
            );
            return result != null && result > 0;
        } catch (Exception e) {
            log.error("释放分布式锁异常, key={}", lockKey, e);
            return false;
        }
    }
}
