package com.platform.common.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class CacheUtil {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 设置缓存
     */
    public void set(String key, Object value) {
        set(key, value, 3600); // 默认1小时
    }

    /**
     * 设置缓存（带过期时间，单位秒）
     */
    public void set(String key, Object value, long timeout) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
            log.debug("缓存设置成功: key={}, timeout={}s", key, timeout);
        } catch (Exception e) {
            log.error("缓存设置失败: {}", e.getMessage());
        }
    }

    /**
     * 获取缓存
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                log.debug("缓存命中: key={}", key);
                return (T) value;
            }
            log.debug("缓存未命中: key={}", key);
            return null;
        } catch (Exception e) {
            log.error("缓存获取失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 删除缓存
     */
    public boolean delete(String key) {
        try {
            Boolean result = redisTemplate.delete(key);
            log.debug("缓存删除: key={}, result={}", key, result);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("缓存删除失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 判断缓存是否存在
     */
    public boolean exists(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.error("缓存存在检查失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 缓存键生成 - 用户信息
     */
    public static String userKey(Long userId) {
        return "user:" + userId;
    }

    /**
     * 缓存键生成 - 用户列表
     */
    public static String userListKey() {
        return "user:list";
    }

    /**
     * 缓存键生成 - 系统配置
     */
    public static String configKey(String configKey) {
        return "config:" + configKey;
    }

    /**
     * 缓存键生成 - 钱包余额
     */
    public static String walletKey(Long userId, String currency) {
        return "wallet:" + userId + ":" + currency;
    }

    /**
     * 缓存键生成 - Token 黑名单
     */
    public static String tokenBlacklistKey(String token) {
        return "token:blacklist:" + token;
    }
}