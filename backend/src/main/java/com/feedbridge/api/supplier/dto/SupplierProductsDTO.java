package com.feedbridge.api.supplier.dto;
/*
 * 공급업체별 상품 API의 요청·응답 DTO이다.
 * supplierId, productId, leadTimeDays, isActive를 프론트와 주고받는다.
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SupplierProductsDTO {
    private Long supplierProductId;
    private Long supplierId;
    private Long productId;
    private Integer leadTimeDays;
    private String isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
