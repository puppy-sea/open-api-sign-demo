package com.example.openapi.demo.dto;

public record OpenApiHeaders(
        String appKey,
        String token,
        long timestamp,
        String nonce,
        String sign
) {
}
