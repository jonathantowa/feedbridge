package com.feedbridge.api.supplier.entity;
/*
 * suppliers 테이블의 공급업체 정보와 연결되는 Entity이다.
 * 생성·수정·비활성화에 필요한 값은 SupplierService가 Setter로 입력한다.
 */

import com.feedbridge.api.auth.entity.Business;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/*
 * 공급업체 정보를 나타내는 엔티티이다.
 * suppliers 테이블의 한 행과 연결된다.
 *
 * @Column의 nullable·length는 schema.sql의 Oracle 컬럼 명세를 표현한다.
 * DB는 NOT NULL·CHECK·FK 제약을 수행하고, Service는 사업자 소유권과 삭제 가능 여부를 검증한다.
 * Bean Validation은 현재 요청 DTO에 적용하지 않으며, 이후 @Valid 도입 시 DTO에서 별도로 처리한다.
 */
@Entity
@Table(name = "suppliers")
@Getter
@Setter
@NoArgsConstructor
public class Supplier {

    // 공급업체 기본키
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "supplier_id")
    private Long supplierId;

    /*
     * 공급업체를 관리하는 사업자이다.
     * 하나의 사업자는 여러 공급업체를 등록할 수 있다.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    // 공급업체명
    @Column(name = "supplier_name", nullable = false, length = 100)
    private String supplierName;

    // 공급업체 연락처
    @Column(name = "contact_number", length = 30)
    private String contactNumber;

    // 공급업체 주소
    @Column(name = "address", length = 255)
    private String address;

    // 활성 여부: Y는 활성, N은 비활성
    @Column(name = "is_active", nullable = false, length = 1)
    private String isActive;

    // 공급업체 등록 시각
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 공급업체 정보 최종 수정 시각
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
