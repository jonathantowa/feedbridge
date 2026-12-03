package com.feedbridge.api.farm.dto;
/*
 * 농가별 사료 보유량 API의 요청·응답 DTO이다.
 * productId, reportedStockKg, reportedAt, dataSource를 프론트와 주고받는다.
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FarmFeedProfilesDTO {
    private Long profileId;
    private Long farmId;
    private Long productId;
    private BigDecimal reportedStockKg;
    private LocalDateTime reportedAt;
    private String dataSource;
}
