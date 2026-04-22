package com.example.openapi.demo.client;

import java.util.Map;

public record SignedRefundRequest(
        Map<String, String> headers,
        String bodyJson
) {

    public String header(String name) {
        return headers.get(name);
    }
}
