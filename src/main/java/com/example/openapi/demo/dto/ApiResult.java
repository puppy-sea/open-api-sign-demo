package com.example.openapi.demo.dto;

import com.example.openapi.demo.model.ErrorCode;

public record ApiResult<T>(
        boolean success,
        String code,
        String message,
        T data
) {

    public static <T> ApiResult<T> success(String message, T data) {
        return new ApiResult<>(true, ErrorCode.SUCCESS.code(), message, data);
    }

    public static <T> ApiResult<T> failure(ErrorCode errorCode, String message) {
        return new ApiResult<>(false, errorCode.code(), message, null);
    }
}
