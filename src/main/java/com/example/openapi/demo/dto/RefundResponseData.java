package com.example.openapi.demo.dto;

public record RefundResponseData(
        String refundNo,
        String orderNo,
        String partnerRequestNo,
        Integer refundAmountFen,
        String status
) {
}
