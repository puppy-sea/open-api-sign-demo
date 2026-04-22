package com.example.openapi.demo.security;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryNonceStore implements NonceStore {

    private final Map<String, Long> usedNonces = new ConcurrentHashMap<>();

    @Override
    public boolean tryUse(String appKey, String nonce, Duration ttl) {
        long now = System.currentTimeMillis();
        long expireAt = now + ttl.toMillis();
        usedNonces.entrySet().removeIf(entry -> entry.getValue() < now);
        return usedNonces.putIfAbsent(appKey + ":" + nonce, expireAt) == null;
    }
}
