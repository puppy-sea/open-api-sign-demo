package com.example.openapi.demo;

import com.example.openapi.demo.client.OpenApiClientSigner;
import com.example.openapi.demo.client.SignedRefundRequest;
import com.example.openapi.demo.config.OpenApiSecurityProperties;
import com.example.openapi.demo.dto.OpenApiHeaders;
import com.example.openapi.demo.dto.RefundRequest;
import com.example.openapi.demo.entity.OpenApiClientEntity;
import com.example.openapi.demo.exception.OpenApiException;
import com.example.openapi.demo.model.ErrorCode;
import com.example.openapi.demo.repository.OpenApiClientRepository;
import com.example.openapi.demo.security.InMemoryNonceStore;
import com.example.openapi.demo.service.OpenApiSecurityService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OpenApiSecurityServiceTest {

    private static final String PATH = "/open-api/refund";

    private OpenApiClientRepository openApiClientRepository;
    private OpenApiSecurityService openApiSecurityService;
    private OpenApiClientSigner openApiClientSigner;
    private Clock fixedClock;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2026-04-22T09:30:00Z"), ZoneOffset.UTC);
        openApiClientRepository = mock(OpenApiClientRepository.class);

        OpenApiSecurityProperties properties = new OpenApiSecurityProperties();
        properties.setAllowedWindowSeconds(300);

        ObjectMapper objectMapper = new ObjectMapper();
        openApiSecurityService = new OpenApiSecurityService(
                openApiClientRepository,
                new InMemoryNonceStore(),
                objectMapper,
                fixedClock,
                properties
        );
        openApiClientSigner = new OpenApiClientSigner(
                "demo-app",
                "demo-secret-123456",
                "token-partner-A",
                objectMapper,
                fixedClock
        );

        when(openApiClientRepository.findByAppKey("demo-app"))
                .thenReturn(Optional.of(enabledClient()));
    }

    @Test
    void shouldAcceptValidRequest() {
        RefundRequest request = new RefundRequest("ORDER-1001", "REQ-1001", 1999, "user cancel");
        SignedRefundRequest signedRequest = openApiClientSigner.signRefund(request);

        OpenApiSecurityService.VerifiedClient verifiedClient = openApiSecurityService.verify(
                "POST",
                PATH,
                headersFrom(signedRequest),
                request
        );

        assertEquals("demo-app", verifiedClient.client().getAppKey());
        assertTrue(verifiedClient.canonicalBody().contains("\"orderNo\":\"ORDER-1001\""));
    }

    @Test
    void shouldRejectInvalidToken() {
        RefundRequest request = new RefundRequest("ORDER-1001", "REQ-1001", 1999, "user cancel");
        SignedRefundRequest signedRequest = openApiClientSigner.signRefund(request);
        OpenApiHeaders badHeaders = new OpenApiHeaders(
                signedRequest.header("appKey"),
                "wrong-token",
                Long.parseLong(signedRequest.header("timestamp")),
                signedRequest.header("nonce"),
                signedRequest.header("sign")
        );

        OpenApiException ex = assertThrows(
                OpenApiException.class,
                () -> openApiSecurityService.verify("POST", PATH, badHeaders, request)
        );

        assertEquals(ErrorCode.TOKEN_INVALID, ex.getErrorCode());
    }

    @Test
    void shouldRejectTamperedBody() {
        RefundRequest request = new RefundRequest("ORDER-1001", "REQ-1001", 1999, "user cancel");
        SignedRefundRequest signedRequest = openApiClientSigner.signRefund(request);
        RefundRequest tamperedRequest = new RefundRequest("ORDER-1001", "REQ-1001", 1, "tampered");

        OpenApiException ex = assertThrows(
                OpenApiException.class,
                () -> openApiSecurityService.verify("POST", PATH, headersFrom(signedRequest), tamperedRequest)
        );

        assertEquals(ErrorCode.SIGN_INVALID, ex.getErrorCode());
    }

    @Test
    void shouldRejectReplayRequest() {
        RefundRequest request = new RefundRequest("ORDER-1001", "REQ-1001", 1999, "user cancel");
        SignedRefundRequest signedRequest = openApiClientSigner.signRefund(request, PATH, fixedClock.millis(), "nonce-001");
        OpenApiHeaders headers = headersFrom(signedRequest);

        openApiSecurityService.verify("POST", PATH, headers, request);

        OpenApiException ex = assertThrows(
                OpenApiException.class,
                () -> openApiSecurityService.verify("POST", PATH, headers, request)
        );

        assertEquals(ErrorCode.NONCE_REPLAY, ex.getErrorCode());
    }

    @Test
    void shouldRejectExpiredTimestamp() {
        RefundRequest request = new RefundRequest("ORDER-1001", "REQ-1001", 1999, "user cancel");
        long expiredTimestamp = fixedClock.millis() - 10 * 60 * 1000L;
        SignedRefundRequest signedRequest = openApiClientSigner.signRefund(request, PATH, expiredTimestamp, "nonce-expired-001");

        OpenApiException ex = assertThrows(
                OpenApiException.class,
                () -> openApiSecurityService.verify("POST", PATH, headersFrom(signedRequest), request)
        );

        assertEquals(ErrorCode.TIMESTAMP_EXPIRED, ex.getErrorCode());
    }

    private OpenApiHeaders headersFrom(SignedRefundRequest signedRequest) {
        return new OpenApiHeaders(
                signedRequest.header("appKey"),
                signedRequest.header("token"),
                Long.parseLong(signedRequest.header("timestamp")),
                signedRequest.header("nonce"),
                signedRequest.header("sign")
        );
    }

    private OpenApiClientEntity enabledClient() {
        OpenApiClientEntity entity = new OpenApiClientEntity();
        entity.setAppKey("demo-app");
        entity.setAppSecret("demo-secret-123456");
        entity.setAccessToken("token-partner-A");
        entity.setPartnerName("Demo Partner A");
        entity.setEnabled(true);
        return entity;
    }
}
