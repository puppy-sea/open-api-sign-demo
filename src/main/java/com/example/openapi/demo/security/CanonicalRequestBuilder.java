package com.example.openapi.demo.security;

import java.util.Locale;

public final class CanonicalRequestBuilder {

    private CanonicalRequestBuilder() {
    }

    public static String build(
            String method,
            String path,
            String appKey,
            String token,
            long timestamp,
            String nonce,
            String body
    ) {
        String bodyHash = SignatureUtils.sha256Hex(body == null ? "" : body);
        return String.join("\n",
                method.toUpperCase(Locale.ROOT),
                path,
                appKey,
                token,
                String.valueOf(timestamp),
                nonce,
                bodyHash
        );
    }
}
