package com.example.openapi.demo.model;

public enum ErrorCode {
    SUCCESS("SUCCESS"),
    PARAM_INVALID("PARAM_INVALID"),
    APP_KEY_INVALID("APP_KEY_INVALID"),
    CLIENT_DISABLED("CLIENT_DISABLED"),
    TOKEN_INVALID("TOKEN_INVALID"),
    TIMESTAMP_EXPIRED("TIMESTAMP_EXPIRED"),
    NONCE_REPLAY("NONCE_REPLAY"),
    SIGN_INVALID("SIGN_INVALID"),
    BIZ_DUPLICATE("BIZ_DUPLICATE"),
    SYSTEM_ERROR("SYSTEM_ERROR");

    private final String code;

    ErrorCode(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
