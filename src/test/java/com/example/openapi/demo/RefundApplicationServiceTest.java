package com.example.openapi.demo;

import com.example.openapi.demo.dto.OpenApiHeaders;
import com.example.openapi.demo.dto.RefundRequest;
import com.example.openapi.demo.entity.OpenApiClientEntity;
import com.example.openapi.demo.entity.RefundOrderEntity;
import com.example.openapi.demo.exception.OpenApiException;
import com.example.openapi.demo.model.ErrorCode;
import com.example.openapi.demo.repository.RefundOrderRepository;
import com.example.openapi.demo.service.OpenApiSecurityService;
import com.example.openapi.demo.service.RefundApplicationService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RefundApplicationServiceTest {

    @Test
    void shouldRejectDuplicatePartnerRequestNoWhenBusinessDataDiffers() {
        OpenApiSecurityService openApiSecurityService = mock(OpenApiSecurityService.class);
        RefundOrderRepository refundOrderRepository = mock(RefundOrderRepository.class);
        RefundApplicationService refundApplicationService =
                new RefundApplicationService(openApiSecurityService, refundOrderRepository);

        OpenApiClientEntity client = new OpenApiClientEntity();
        client.setAppKey("demo-app");

        when(openApiSecurityService.verify(
                "POST",
                "/open-api/refund",
                new OpenApiHeaders("demo-app", "token-partner-A", 1713772800000L, "nonce-001", "sign-001"),
                new RefundRequest("ORDER-1001", "REQ-1001", 2999, "changed")
        )).thenReturn(new OpenApiSecurityService.VerifiedClient(client, "{}"));

        RefundOrderEntity existingOrder = new RefundOrderEntity();
        existingOrder.setAppKey("demo-app");
        existingOrder.setPartnerRequestNo("REQ-1001");
        existingOrder.setOrderNo("ORDER-1001");
        existingOrder.setRefundAmountFen(1999);
        existingOrder.setReason("original");
        existingOrder.setStatus("ACCEPTED");
        existingOrder.setRefundNo("RF20260422000000123456");

        when(refundOrderRepository.findByAppKeyAndPartnerRequestNo("demo-app", "REQ-1001"))
                .thenReturn(Optional.of(existingOrder));

        OpenApiException ex = assertThrows(
                OpenApiException.class,
                () -> refundApplicationService.submitRefund(
                        "POST",
                        "/open-api/refund",
                        new OpenApiHeaders("demo-app", "token-partner-A", 1713772800000L, "nonce-001", "sign-001"),
                        new RefundRequest("ORDER-1001", "REQ-1001", 2999, "changed")
                )
        );

        assertEquals(ErrorCode.BIZ_DUPLICATE, ex.getErrorCode());
    }
}
