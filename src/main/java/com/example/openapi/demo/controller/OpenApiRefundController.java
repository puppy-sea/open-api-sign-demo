package com.example.openapi.demo.controller;

import com.example.openapi.demo.dto.ApiResult;
import com.example.openapi.demo.dto.OpenApiHeaders;
import com.example.openapi.demo.dto.RefundRequest;
import com.example.openapi.demo.dto.RefundResponseData;
import com.example.openapi.demo.service.RefundApplicationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/open-api")
public class OpenApiRefundController {

    private final RefundApplicationService refundApplicationService;

    public OpenApiRefundController(RefundApplicationService refundApplicationService) {
        this.refundApplicationService = refundApplicationService;
    }

    @PostMapping("/refund")
    public ApiResult<RefundResponseData> refund(@RequestHeader("appKey") String appKey,
                                                @RequestHeader("token") String token,
                                                @RequestHeader("timestamp") long timestamp,
                                                @RequestHeader("nonce") String nonce,
                                                @RequestHeader("sign") String sign,
                                                @Valid @RequestBody RefundRequest request,
                                                HttpServletRequest httpServletRequest) {
        OpenApiHeaders headers = new OpenApiHeaders(appKey, token, timestamp, nonce, sign);
        return refundApplicationService.submitRefund(
                httpServletRequest.getMethod(),
                httpServletRequest.getRequestURI(),
                headers,
                request
        );
    }
}
