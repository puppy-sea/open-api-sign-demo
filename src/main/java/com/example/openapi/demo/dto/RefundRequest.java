package com.example.openapi.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RefundRequest(
        @NotBlank(message = "orderNo cannot be blank")
        @Size(max = 64, message = "orderNo is too long")
        String orderNo,

        @NotBlank(message = "partnerRequestNo cannot be blank")
        @Size(max = 64, message = "partnerRequestNo is too long")
        String partnerRequestNo,

        @NotNull(message = "refundAmountFen cannot be null")
        @Positive(message = "refundAmountFen must be positive")
        Integer refundAmountFen,

        @NotBlank(message = "reason cannot be blank")
        @Size(max = 128, message = "reason is too long")
        String reason
) {
}
