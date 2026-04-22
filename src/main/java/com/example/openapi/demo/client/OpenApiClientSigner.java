package com.example.openapi.demo.client;

import com.example.openapi.demo.dto.RefundRequest;
import com.example.openapi.demo.security.CanonicalRequestBuilder;
import com.example.openapi.demo.security.JsonCanonicalizer;
import com.example.openapi.demo.security.SignatureUtils;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class OpenApiClientSigner {

    private final String appKey;
    private final String appSecret;
    private final String token;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public OpenApiClientSigner(String appKey,
                               String appSecret,
                               String token,
                               ObjectMapper objectMapper,
                               Clock clock) {
        this.appKey = appKey;
        this.appSecret = appSecret;
        this.token = token;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    public SignedRefundRequest signRefund(RefundRequest request) {
        return signRefund(request, "/open-api/refund", clock.millis(), UUID.randomUUID().toString());
    }

    public SignedRefundRequest signRefund(RefundRequest request,
                                          String path,
                                          long timestamp,
                                          String nonce) {
        String bodyJson = JsonCanonicalizer.toCanonicalJson(objectMapper.convertValue(request, Object.class));
        String canonicalText = CanonicalRequestBuilder.build(
                "POST",
                path,
                appKey,
                token,
                timestamp,
                nonce,
                bodyJson
        );
        String sign = SignatureUtils.hmacSha256Hex(appSecret, canonicalText);

        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("appKey", appKey);
        headers.put("token", token);
        headers.put("timestamp", String.valueOf(timestamp));
        headers.put("nonce", nonce);
        headers.put("sign", sign);
        return new SignedRefundRequest(headers, bodyJson);
    }
}
