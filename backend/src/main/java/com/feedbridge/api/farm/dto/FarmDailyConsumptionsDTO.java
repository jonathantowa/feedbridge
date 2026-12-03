package com.feedbridge.api.farm.dto;
/*
 * 농가별 일일 소비량 API의 요청·응답 DTO이다.
 * productId, usageDate, consumedKg, dataSource를 프론트와 주고받는다.
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FarmDailyConsumptionsDTO {
    private Long consumptionId;
    private Long farmId;
    private Long productId;
    private LocalDate usageDate;
    private BigDecimal consumedKg;
    private String dataSource;
    private LocalDateTime createdAt;
}
