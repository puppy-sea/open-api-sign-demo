package com.example.openapi.demo.service;

import com.example.openapi.demo.dto.ApiResult;
import com.example.openapi.demo.dto.OpenApiHeaders;
import com.example.openapi.demo.dto.RefundRequest;
import com.example.openapi.demo.dto.RefundResponseData;
import com.example.openapi.demo.entity.RefundOrderEntity;
import com.example.openapi.demo.exception.OpenApiException;
import com.example.openapi.demo.model.ErrorCode;
import com.example.openapi.demo.repository.RefundOrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class RefundApplicationService {

    private static final String ACCEPTED = "ACCEPTED";
    private static final DateTimeFormatter REFUND_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OpenApiSecurityService openApiSecurityService;
    private final RefundOrderRepository refundOrderRepository;

    public RefundApplicationService(OpenApiSecurityService openApiSecurityService,
                                    RefundOrderRepository refundOrderRepository) {
        this.openApiSecurityService = openApiSecurityService;
        this.refundOrderRepository = refundOrderRepository;
    }

    @Transactional
    public ApiResult<RefundResponseData> submitRefund(String method,
                                                      String path,
                                                      OpenApiHeaders headers,
                                                      RefundRequest request) {
        OpenApiSecurityService.VerifiedClient verifiedClient =
                openApiSecurityService.verify(method, path, headers, request);

        Optional<RefundOrderEntity> existingOrder = refundOrderRepository.findByAppKeyAndPartnerRequestNo(
                verifiedClient.client().getAppKey(),
                request.partnerRequestNo()
        );
        if (existingOrder.isPresent()) {
            RefundOrderEntity entity = existingOrder.get();
            if (!matchesSameBusiness(entity, request)) {
                throw new OpenApiException(
                        ErrorCode.BIZ_DUPLICATE,
                        HttpStatus.BAD_REQUEST,
                        "partnerRequestNo has already been used with different business data"
                );
            }
            return ApiResult.success("Duplicate request, returning existing result", toResponse(entity));
        }

        RefundOrderEntity entity = new RefundOrderEntity();
        entity.setRefundNo(generateRefundNo());
        entity.setAppKey(verifiedClient.client().getAppKey());
        entity.setPartnerRequestNo(request.partnerRequestNo());
        entity.setOrderNo(request.orderNo());
        entity.setRefundAmountFen(request.refundAmountFen());
        entity.setReason(request.reason());
        entity.setRequestSign(headers.sign());
        entity.setRawBody(verifiedClient.canonicalBody());
        entity.setStatus(ACCEPTED);

        RefundOrderEntity saved = refundOrderRepository.save(entity);
        return ApiResult.success("Refund request accepted", toResponse(saved));
    }

    private boolean matchesSameBusiness(RefundOrderEntity entity, RefundRequest request) {
        return entity.getOrderNo().equals(request.orderNo())
                && entity.getRefundAmountFen().equals(request.refundAmountFen())
                && entity.getReason().equals(request.reason());
    }

    private RefundResponseData toResponse(RefundOrderEntity entity) {
        return new RefundResponseData(
                entity.getRefundNo(),
                entity.getOrderNo(),
                entity.getPartnerRequestNo(),
                entity.getRefundAmountFen(),
                entity.getStatus()
        );
    }

    private String generateRefundNo() {
        return "RF"
                + REFUND_NO_FORMATTER.format(LocalDateTime.now())
                + ThreadLocalRandom.current().nextInt(100000, 999999);
    }
}
