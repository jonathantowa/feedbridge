package com.feedbridge.api.farm.entity;
/*
 * farms 테이블 한 행과 연결되는 농가 Entity이다.
 * 생성·수정·비활성화에 필요한 값은 FarmService가 Setter로 입력한다.
 */

import com.feedbridge.api.auth.entity.Business;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/*
 * farms 테이블과 연결되는 농가 Entity이다.
 *
 * 농가의 기본 정보와 소속 사업자를 저장한다.
 * 농가 생성·수정·비활성화 값은 FarmService에서 Lombok setter로 입력한다.
 *
 * @Column의 nullable·length·precision은 schema.sql의 Oracle 컬럼 명세를 표현한다.
 * DB는 NOT NULL·CHECK·FK 제약을 수행하고, Service는 사업자 소유권과 삭제 가능 여부를 검증한다.
 * Bean Validation은 현재 요청 DTO에 적용하지 않으며, 이후 @Valid 도입 시 DTO에서 별도로 처리한다.
 */
@Entity
@Table(name = "farms")
@Getter
@Setter
@NoArgsConstructor
public class Farm {

    // farms 테이블의 기본키
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "farm_id")
    private Long farmId;

    /*
     * 농가가 소속된 사업자와의 다대일 관계이다.
     *
     * 하나의 사업자는 여러 농가를 관리할 수 있다.
     * BUSINESS 권한 사용자는 자신이 소속된 사업자의 농가만 접근할 수 있다.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    // 농가명
    @Column(name = "farm_name", nullable = false, length = 100)
    private String farmName;

    // 농가 연락처
    @Column(name = "contact_number", length = 30)
    private String contactNumber;

    // 농가 주소
    @Column(name = "address", length = 255)
    private String address;

    /*
     * 주문 후 농가까지 납품하는 데 걸리는 기준 일수이다.
     *
     * 값이 없으면 FarmService에서 0으로 처리한다.
     */
    @Column(name = "delivery_lead_days", nullable = false, precision = 10)
    private Integer deliveryLeadDays = 0;

    /*
     * 농가 운영 상태이다.
     *
     * Y: 활성
     * N: 비활성
     */
    @Column(name = "is_active", nullable = false, length = 1)
    private String isActive = "Y";

    // 농가 생성 시각
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 농가 정보 마지막 수정 시각
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
