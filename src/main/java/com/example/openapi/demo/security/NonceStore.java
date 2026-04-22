package com.example.openapi.demo.security;

import java.time.Duration;

public interface NonceStore {

    boolean tryUse(String appKey, String nonce, Duration ttl);
}
