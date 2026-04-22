package com.example.openapi.demo.exception;

import com.example.openapi.demo.model.ErrorCode;
import org.springframework.http.HttpStatus;

public class OpenApiException extends RuntimeException {

    private final ErrorCode errorCode;
    private final HttpStatus status;

    public OpenApiException(ErrorCode errorCode, HttpStatus status, String message) {
        super(message);
        this.errorCode = errorCode;
        this.status = status;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
