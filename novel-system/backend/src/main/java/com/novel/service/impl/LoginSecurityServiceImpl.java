package com.novel.service.impl;

import com.novel.service.LoginSecurityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 登录安全服务实现类
 * 基于Redis实现登录失败次数限制和账号锁定机制
 */
@Slf4j
@Service
public class LoginSecurityServiceImpl implements LoginSecurityService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /** 登录失败次数限制 */
    private static final int MAX_LOGIN_FAILURES = 5;
    
    /** 锁定时间（分钟） */
    private static final int LOCK_DURATION_MINUTES = 30;
    
    /** 失败记录过期时间（分钟） */
    private static final int FAILURE_RECORD_EXPIRE_MINUTES = 60;
    
    /** Redis Key前缀 - 登录失败次数 */
    private static final String LOGIN_FAILURE_KEY_PREFIX = "login:failure:";
    
    /** Redis Key前缀 - 账号锁定状态 */
    private static final String LOGIN_LOCK_KEY_PREFIX = "login:lock:";

    @Override
    public boolean isAccountLocked(String username) {
        String lockKey = LOGIN_LOCK_KEY_PREFIX + username;
        Boolean isLocked = redisTemplate.hasKey(lockKey);
        return Boolean.TRUE.equals(isLocked);
    }

    @Override
    public void recordLoginFailure(String username) {
        String failureKey = LOGIN_FAILURE_KEY_PREFIX + username;
        String lockKey = LOGIN_LOCK_KEY_PREFIX + username;
        
        // 增加失败次数
        Long failureCount = redisTemplate.opsForValue().increment(failureKey);
        
        // 设置失败记录过期时间（仅首次设置）
        if (failureCount != null && failureCount == 1) {
            redisTemplate.expire(failureKey, FAILURE_RECORD_EXPIRE_MINUTES, TimeUnit.MINUTES);
        }
        
        log.warn("[登录安全] 登录失败 - username={}, failureCount={}", username, failureCount);
        
        // 检查是否达到锁定阈值
        if (failureCount != null && failureCount >= MAX_LOGIN_FAILURES) {
            // 锁定账号
            redisTemplate.opsForValue().set(lockKey, "locked", LOCK_DURATION_MINUTES, TimeUnit.MINUTES);
            // 清除失败计数
            redisTemplate.delete(failureKey);
            log.warn("[登录安全] 账号已锁定 - username={}, lockDuration={}分钟", username, LOCK_DURATION_MINUTES);
        }
    }

    @Override
    public void clearLoginFailure(String username) {
        String failureKey = LOGIN_FAILURE_KEY_PREFIX + username;
        String lockKey = LOGIN_LOCK_KEY_PREFIX + username;
        
        // 清除失败记录
        redisTemplate.delete(failureKey);
        // 清除锁定状态
        redisTemplate.delete(lockKey);
        
        log.info("[登录安全] 清除登录失败记录 - username={}", username);
    }

    @Override
    public long getRemainingLockTime(String username) {
        String lockKey = LOGIN_LOCK_KEY_PREFIX + username;
        Long ttl = redisTemplate.getExpire(lockKey, TimeUnit.MINUTES);
        return ttl != null && ttl > 0 ? ttl : 0;
    }
}
