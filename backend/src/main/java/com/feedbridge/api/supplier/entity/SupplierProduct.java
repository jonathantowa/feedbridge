package com.feedbridge.api.supplier.entity;
/*
 * supplier_products 테이블의 공급업체·상품 연결 정보와 연결되는 Entity이다.
 * 납품 소요일과 활성 상태는 SupplierProductService가 Setter로 관리한다.
 */

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/*
 * 공급업체가 취급하는 상품 정보를 나타내는 엔티티이다.
 * supplier_products 테이블의 한 행과 연결된다.
 *
 * @Column의 nullable·precision·length는 schema.sql의 Oracle 컬럼 명세를 표현한다.
 * DB는 NOT NULL·UNIQUE·CHECK·FK 제약을 수행하고, Service는 공급업체 소유권과 상품 연결 규칙을 검증한다.
 * Bean Validation은 현재 요청 DTO에 적용하지 않으며, 이후 @Valid 도입 시 DTO에서 별도로 처리한다.
 */
@Entity
@Table(name = "supplier_products")
@Getter
@Setter
@NoArgsConstructor
public class SupplierProduct {

    // 공급업체별 상품 연결 기록의 기본키
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "supplier_product_id")
    private Long supplierProductId;

    /*
     * 상품을 취급하는 공급업체이다.
     * 하나의 공급업체는 여러 상품을 취급할 수 있다.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    // 취급 상품의 식별자
    @Column(name = "product_id", nullable = false, precision = 19)
    private Long productId;

    // 공급업체에 발주한 뒤 상품을 받기까지 걸리는 예상 일수
    @Column(name = "lead_time_days", nullable = false, precision = 10)
    private Integer leadTimeDays;

    // 활성 여부: Y는 활성, N은 비활성
    @Column(name = "is_active", nullable = false, length = 1)
    private String isActive;

    // 공급업체별 상품 연결을 생성한 시각
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 납품 소요일 또는 활성 상태를 수정한 시각
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
