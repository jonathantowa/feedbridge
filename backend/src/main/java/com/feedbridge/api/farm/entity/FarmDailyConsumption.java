package com.feedbridge.api.farm.entity;
/*
 * farm_daily_consumptions 테이블의 농가별 일일 소비 기록과 연결되는 Entity이다.
 * 생성·수정에 필요한 값은 FarmDailyConsumptionService가 Setter로 입력한다.
 */

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/*
 * 농가별·상품별 일일 사료 소비 기록을 나타내는 엔티티이다.
 * farm_daily_consumptions 테이블의 한 행과 대응한다.
 *
 * @Column의 nullable·length·precision·scale은 schema.sql의 Oracle 컬럼 명세를 표현한다.
 * DB는 NOT NULL·UNIQUE·CHECK·FK 제약을 수행하고, Service는 소비량 범위·중복·농가 소유권을 검증한다.
 * Bean Validation은 현재 요청 DTO에 적용하지 않으며, 이후 @Valid 도입 시 DTO에서 별도로 처리한다.
 */
@Entity
@Table(name = "farm_daily_consumptions")
@Getter
@Setter
@NoArgsConstructor
public class FarmDailyConsumption {

    // 일일 소비 기록의 기본키
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "consumption_id")
    private Long consumptionId;

    /*
     * 소비 기록이 속한 농가이다.
     * 여러 소비 기록은 하나의 농가에 연결될 수 있으므로 ManyToOne 관계를 사용한다.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farm_id", nullable = false)
    private Farm farm;

    // 소비한 사료 상품의 식별자
    @Column(name = "product_id", nullable = false, precision = 19)
    private Long productId;

    // 사료를 사용한 날짜
    @Column(name = "usage_date", nullable = false)
    private LocalDate usageDate;

    // 해당 날짜에 소비한 사료량(kg)
    @Column(name = "consumed_kg", nullable = false, precision = 12, scale = 2)
    private BigDecimal consumedKg;

    // 소비량 데이터의 등록 출처 예: REPORTED
    @Column(name = "data_source", nullable = false, length = 20)
    private String dataSource;

    // 소비 기록을 생성한 시각
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
