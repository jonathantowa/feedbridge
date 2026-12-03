package com.feedbridge.api.product.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/*
 * products 테이블에 대응하는 상품 조회 Entity이다.
 * @Column의 nullable·length·precision·scale은 schema.sql의 Oracle 컬럼 명세를 표현한다.
 * DB는 NOT NULL·UNIQUE·CHECK·FK 제약을 수행하며, 이 Entity는 상품 조회 매핑을 담당한다.
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "business_id", nullable = false, precision = 19)
    private Long businessId;

    @Column(name = "product_code", nullable = false, length = 30)
    private String productCode;

    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    @Column(name = "livestock_type", nullable = false, length = 30)
    private String livestockType;

    @Column(name = "feeding_stage", nullable = false, length = 30)
    private String feedingStage;

    @Column(name = "package_weight_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal packageWeightKg;

    @Column(name = "safety_stock_kg", nullable = false, precision = 12, scale = 2)
    private BigDecimal safetyStockKg;

    @Column(name = "supply_status", nullable = false, length = 20)
    private String supplyStatus;

    @Column(name = "supply_block_reason", length = 255)
    private String supplyBlockReason;

    @Column(name = "supply_status_changed_at", nullable = false)
    private LocalDateTime supplyStatusChangedAt;

    @Column(name = "is_active", nullable = false, length = 1)
    private String isActive;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected Product() {
    }

    public Long getProductId() { return productId; }
    public Long getBusinessId() { return businessId; }
    public String getProductCode() { return productCode; }
    public String getProductName() { return productName; }
    public String getLivestockType() { return livestockType; }
    public String getFeedingStage() { return feedingStage; }
    public BigDecimal getPackageWeightKg() { return packageWeightKg; }
    public BigDecimal getSafetyStockKg() { return safetyStockKg; }
    public String getSupplyStatus() { return supplyStatus; }
    public String getSupplyBlockReason() { return supplyBlockReason; }
    public LocalDateTime getSupplyStatusChangedAt() { return supplyStatusChangedAt; }
    public String getIsActive() { return isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
