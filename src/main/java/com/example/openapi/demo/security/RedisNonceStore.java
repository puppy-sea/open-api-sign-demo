package com.example.openapi.demo.security;

import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;

public class RedisNonceStore implements NonceStore {

    private final StringRedisTemplate stringRedisTemplate;
    private final String nonceKeyPrefix;

    public RedisNonceStore(StringRedisTemplate stringRedisTemplate, String nonceKeyPrefix) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.nonceKeyPrefix = nonceKeyPrefix;
    }

    @Override
    public boolean tryUse(String appKey, String nonce, Duration ttl) {
        String cacheKey = nonceKeyPrefix + appKey + ":" + nonce;
        Boolean success = stringRedisTemplate.opsForValue().setIfAbsent(cacheKey, "1", ttl);
        return Boolean.TRUE.equals(success);
    }
}
