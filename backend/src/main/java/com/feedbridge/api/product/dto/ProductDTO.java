package com.feedbridge.api.product.dto;

import com.feedbridge.api.product.entity.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 상품 조회 API가 프론트엔드에 반환하는 응답 DTO이다. */
public record ProductDTO(
        Long productId,
        Long businessId,
        String productCode,
        String productName,
        String livestockType,
        String feedingStage,
        BigDecimal packageWeightKg,
        BigDecimal safetyStockKg,
        String supplyStatus,
        String supplyBlockReason,
        LocalDateTime supplyStatusChangedAt,
        String isActive,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ProductDTO from(Product product) {
        return new ProductDTO(
                product.getProductId(),
                product.getBusinessId(),
                product.getProductCode(),
                product.getProductName(),
                product.getLivestockType(),
                product.getFeedingStage(),
                product.getPackageWeightKg(),
                product.getSafetyStockKg(),
                product.getSupplyStatus(),
                product.getSupplyBlockReason(),
                product.getSupplyStatusChangedAt(),
                product.getIsActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
