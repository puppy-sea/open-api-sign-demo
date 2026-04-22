package com.example.openapi.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "demo.security")
public class OpenApiSecurityProperties {

    private long allowedWindowSeconds = 300;
    private String nonceKeyPrefix = "openapi:nonce:";
    private NonceStoreType nonceStore = NonceStoreType.REDIS;

    public long getAllowedWindowSeconds() {
        return allowedWindowSeconds;
    }

    public void setAllowedWindowSeconds(long allowedWindowSeconds) {
        this.allowedWindowSeconds = allowedWindowSeconds;
    }

    public String getNonceKeyPrefix() {
        return nonceKeyPrefix;
    }

    public void setNonceKeyPrefix(String nonceKeyPrefix) {
        this.nonceKeyPrefix = nonceKeyPrefix;
    }

    public NonceStoreType getNonceStore() {
        return nonceStore;
    }

    public void setNonceStore(NonceStoreType nonceStore) {
        this.nonceStore = nonceStore;
    }

    public Duration allowedWindow() {
        return Duration.ofSeconds(allowedWindowSeconds);
    }

    public enum NonceStoreType {
        REDIS,
        MEMORY
    }
}
