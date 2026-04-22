package com.example.openapi.demo.repository;

import com.example.openapi.demo.entity.OpenApiClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OpenApiClientRepository extends JpaRepository<OpenApiClientEntity, Long> {

    Optional<OpenApiClientEntity> findByAppKey(String appKey);
}
