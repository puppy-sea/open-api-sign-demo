package com.example.openapi.demo.repository;

import com.example.openapi.demo.entity.RefundOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefundOrderRepository extends JpaRepository<RefundOrderEntity, Long> {

    Optional<RefundOrderEntity> findByAppKeyAndPartnerRequestNo(String appKey, String partnerRequestNo);
}
