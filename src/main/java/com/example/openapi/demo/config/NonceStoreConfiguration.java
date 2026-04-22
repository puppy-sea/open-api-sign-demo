package com.example.openapi.demo.config;

import com.example.openapi.demo.security.InMemoryNonceStore;
import com.example.openapi.demo.security.NonceStore;
import com.example.openapi.demo.security.RedisNonceStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class NonceStoreConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "demo.security", name = "nonce-store", havingValue = "memory")
    public NonceStore inMemoryNonceStore() {
        return new InMemoryNonceStore();
    }

    @Bean
    @ConditionalOnProperty(prefix = "demo.security", name = "nonce-store", havingValue = "redis", matchIfMissing = true)
    public NonceStore redisNonceStore(StringRedisTemplate stringRedisTemplate,
                                      OpenApiSecurityProperties properties) {
        return new RedisNonceStore(stringRedisTemplate, properties.getNonceKeyPrefix());
    }
}
