package com.example.openapi.demo.service;

import com.example.openapi.demo.config.OpenApiSecurityProperties;
import com.example.openapi.demo.dto.OpenApiHeaders;
import com.example.openapi.demo.entity.OpenApiClientEntity;
import com.example.openapi.demo.exception.OpenApiException;
import com.example.openapi.demo.model.ErrorCode;
import com.example.openapi.demo.repository.OpenApiClientRepository;
import com.example.openapi.demo.security.CanonicalRequestBuilder;
import com.example.openapi.demo.security.JsonCanonicalizer;
import com.example.openapi.demo.security.NonceStore;
import com.example.openapi.demo.security.SignatureUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Clock;

@Service
public class OpenApiSecurityService {

    private final OpenApiClientRepository openApiClientRepository;
    private final NonceStore nonceStore;
    private final ObjectMapper objectMapper;
    private final Clock clock;
    private final OpenApiSecurityProperties securityProperties;

    public OpenApiSecurityService(OpenApiClientRepository openApiClientRepository,
                                  NonceStore nonceStore,
                                  ObjectMapper objectMapper,
                                  Clock clock,
                                  OpenApiSecurityProperties securityProperties) {
        this.openApiClientRepository = openApiClientRepository;
        this.nonceStore = nonceStore;
        this.objectMapper = objectMapper;
        this.clock = clock;
        this.securityProperties = securityProperties;
    }

    public VerifiedClient verify(String method, String path, OpenApiHeaders headers, Object requestBody) {
        validateHeaders(headers);

        OpenApiClientEntity client = openApiClientRepository.findByAppKey(headers.appKey())
                .orElseThrow(() -> new OpenApiException(
                        ErrorCode.APP_KEY_INVALID,
                        HttpStatus.UNAUTHORIZED,
                        "appKey is invalid"
                ));

        if (!Boolean.TRUE.equals(client.getEnabled())) {
            throw new OpenApiException(ErrorCode.CLIENT_DISABLED, HttpStatus.FORBIDDEN, "client is disabled");
        }

        if (!client.getAccessToken().equals(headers.token())) {
            throw new OpenApiException(ErrorCode.TOKEN_INVALID, HttpStatus.UNAUTHORIZED, "token is invalid");
        }

        long now = clock.millis();
        long allowedWindowMillis = securityProperties.allowedWindow().toMillis();
        if (Math.abs(now - headers.timestamp()) > allowedWindowMillis) {
            throw new OpenApiException(
                    ErrorCode.TIMESTAMP_EXPIRED,
                    HttpStatus.BAD_REQUEST,
                    "timestamp is outside the allowed window"
            );
        }

        String canonicalBody = JsonCanonicalizer.toCanonicalJson(objectMapper.convertValue(requestBody, Object.class));
        String expectedSign = SignatureUtils.hmacSha256Hex(
                client.getAppSecret(),
                CanonicalRequestBuilder.build(
                        method,
                        path,
                        headers.appKey(),
                        headers.token(),
                        headers.timestamp(),
                        headers.nonce(),
                        canonicalBody
                )
        );

        if (!expectedSign.equalsIgnoreCase(headers.sign())) {
            throw new OpenApiException(
                    ErrorCode.SIGN_INVALID,
                    HttpStatus.UNAUTHORIZED,
                    "sign verification failed"
            );
        }

        boolean firstUse = nonceStore.tryUse(headers.appKey(), headers.nonce(), securityProperties.allowedWindow());
        if (!firstUse) {
            throw new OpenApiException(
                    ErrorCode.NONCE_REPLAY,
                    HttpStatus.CONFLICT,
                    "nonce has already been used"
            );
        }

        return new VerifiedClient(client, canonicalBody);
    }

    private void validateHeaders(OpenApiHeaders headers) {
        if (!StringUtils.hasText(headers.appKey())
                || !StringUtils.hasText(headers.token())
                || !StringUtils.hasText(headers.nonce())
                || !StringUtils.hasText(headers.sign())
                || headers.timestamp() <= 0L) {
            throw new OpenApiException(ErrorCode.PARAM_INVALID, HttpStatus.BAD_REQUEST, "open api headers are invalid");
        }
    }

    public record VerifiedClient(OpenApiClientEntity client, String canonicalBody) {
    }
}
