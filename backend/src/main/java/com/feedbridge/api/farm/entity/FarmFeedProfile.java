package com.feedbridge.api.farm.entity;
/*
 * farm_feed_profiles 테이블의 농가별 상품 보유량 기록과 연결되는 Entity이다.
 * 입력값은 프론트와 Service에서 검증하고 Service가 Setter로 저장 값을 구성한다.
 */

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/*
 * farm_feed_profiles 테이블과 연결되는 농가별 사료 보유량 Entity이다.
 *
 * 특정 농가가 특정 상품을 얼마나 보유하고 있다고 보고했는지 저장한다.
 * 실제 재고를 자동 측정한 값이 아니라 농가가 보고한 보유량이다.
 *
 * 생성·수정 값은 FarmFeedProfileService에서 Lombok setter로 입력한다.
 *
 * @Column의 nullable·length·precision·scale은 schema.sql의 Oracle 컬럼 명세를 표현한다.
 * DB는 NOT NULL·UNIQUE·CHECK·FK 제약을 수행하고, Service는 보유량 범위·중복·농가 소유권을 검증한다.
 * Bean Validation은 현재 요청 DTO에 적용하지 않으며, 이후 @Valid 도입 시 DTO에서 별도로 처리한다.
 */
@Entity
@Table(name = "farm_feed_profiles")
@Getter
@Setter
@NoArgsConstructor
public class FarmFeedProfile {

    // farm_feed_profiles 테이블의 기본키
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "profile_id")
    private Long profileId;

    /*
     * 보유량을 보고한 농가와의 다대일 관계이다.
     *
     * 한 농가는 여러 상품의 보유량을 가질 수 있다.
     * optional = false이므로 Farm 없이 보유량 기록을 생성할 수 없다.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farm_id", nullable = false)
    private Farm farm;

    /*
     * 보유량을 보고한 상품 ID이다.
     *
     * 현재 Product Entity와 직접 연관관계를 맺지 않고
     * 상품 ID 숫자값만 저장한다.
     */
    @Column(name = "product_id", nullable = false, precision = 19)
    private Long productId;

    /*
     * 농가가 보고한 사료 보유량이다.
     *
     * 단위: kg
     * 소수점 둘째 자리까지 저장한다.
     */
    @Column(name = "reported_stock_kg", nullable = false, precision = 12, scale = 2)
    private BigDecimal reportedStockKg;

    /*
     * 농가가 보유량을 보고한 시각이다.
     *
     * 대시보드에서는 보고 시각이 오래된 경우
     * 실제 재고와 다를 수 있으므로 정보 확인 대상으로 분류할 수 있다.
     */
    @Column(name = "reported_at", nullable = false)
    private LocalDateTime reportedAt;

    /*
     * 보유량 데이터의 출처이다.
     *
     * 예: REPORTED, SIMULATED
     */
    @Column(name = "data_source", nullable = false, length = 20)
    private String dataSource;
}
