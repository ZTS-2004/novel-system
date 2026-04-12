package com.novel.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
public class RedisCacheUtil {

    private static final Logger logger = LoggerFactory.getLogger(RedisCacheUtil.class);

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void set(String key, Object value, long timeout, TimeUnit unit) {
        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(key, value, timeout, unit);
            } catch (Exception e) {
                logger.warn("Redis写入失败, key={}: {}", key, e.getMessage());
            }
        }
    }

    public Object get(String key) {
        if (redisTemplate != null) {
            try {
                return redisTemplate.opsForValue().get(key);
            } catch (Exception e) {
                logger.warn("Redis读取失败, key={}: {}", key, e.getMessage());
                return null;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key, TypeReference<T> typeReference) {
        if (redisTemplate != null) {
            try {
                Object value = redisTemplate.opsForValue().get(key);
                if (value != null) {
                    return objectMapper.convertValue(value, typeReference);
                }
            } catch (Exception e) {
                logger.warn("Redis类型转换失败, key={}: {}", key, e.getMessage());
            }
        }
        return null;
    }

    public void delete(String key) {
        if (redisTemplate != null) {
            try {
                redisTemplate.delete(key);
            } catch (Exception e) {
                logger.warn("Redis删除失败, key={}: {}", key, e.getMessage());
            }
        }
    }

    public boolean hasKey(String key) {
        if (redisTemplate != null) {
            try {
                return Boolean.TRUE.equals(redisTemplate.hasKey(key));
            } catch (Exception e) {
                logger.warn("Redis检查key失败, key={}: {}", key, e.getMessage());
                return false;
            }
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
                logger.warn("Redis缓存列表写入失败, key={}: {}", key, e.getMessage());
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
                logger.warn("Redis缓存列表读取失败, key={}: {}", key, e.getMessage());
            }
        }
        return null;
    }

    public Set<String> keys(String pattern) {
        if (redisTemplate != null) {
            try {
                return redisTemplate.keys(pattern);
            } catch (Exception e) {
                logger.warn("Redis keys查询失败, pattern={}: {}", pattern, e.getMessage());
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
                logger.warn("Redis模式删除失败, pattern={}: {}", pattern, e.getMessage());
            }
        }
    }

    public Long getExpire(String key, TimeUnit unit) {
        if (redisTemplate != null) {
            try {
                return redisTemplate.getExpire(key, unit);
            } catch (Exception e) {
                logger.warn("Redis获取过期时间失败, key={}: {}", key, e.getMessage());
                return -1L;
            }
        }
        return -1L;
    }
}
