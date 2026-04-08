package com.novel.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
public class RedisCacheUtil {

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void set(String key, Object value, long timeout, TimeUnit unit) {
        if (redisTemplate != null) {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
        }
    }

    public Object get(String key) {
        if (redisTemplate != null) {
            return redisTemplate.opsForValue().get(key);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key, TypeReference<T> typeReference) {
        if (redisTemplate != null) {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                try {
                    return objectMapper.convertValue(value, typeReference);
                } catch (Exception e) {
                    return null;
                }
            }
        }
        return null;
    }

    public void delete(String key) {
        if (redisTemplate != null) {
            redisTemplate.delete(key);
        }
    }

    public boolean hasKey(String key) {
        if (redisTemplate != null) {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        }
        return false;
    }

    public boolean isAvailable() {
        return redisTemplate != null;
    }

    public <T> void setCacheList(String key, java.util.List<T> list, long timeoutMinutes) {
        if (redisTemplate != null && list != null) {
            try {
                redisTemplate.opsForValue().set(key, list, timeoutMinutes, TimeUnit.MINUTES);
            } catch (Exception e) {
                // 缓存失败不影响主流程
            }
        }
    }

    @SuppressWarnings("unchecked")
    public <T> java.util.List<T> getCacheList(String key, Class<T> clazz) {
        if (redisTemplate != null) {
            try {
                Object value = redisTemplate.opsForValue().get(key);
                if (value != null && java.util.List.class.isAssignableFrom(value.getClass())) {
                    return (java.util.List<T>) value;
                }
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    public Set<String> keys(String pattern) {
        if (redisTemplate != null) {
            try {
                return redisTemplate.keys(pattern);
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    public void deleteByPattern(String pattern) {
        if (redisTemplate != null) {
            try {
                Set<String> keys = redisTemplate.keys(pattern);
                if (keys != null && !keys.isEmpty()) {
                    redisTemplate.delete(keys);
                }
            } catch (Exception e) {
            }
        }
    }

    public Long getExpire(String key, TimeUnit unit) {
        if (redisTemplate != null) {
            return redisTemplate.getExpire(key, unit);
        }
        return -1L;
    }
}
