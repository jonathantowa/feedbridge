package com.feedbridge.api.farm.dto;
/*
 * 농가 CRUD 요청·응답 데이터를 전달하는 DTO이다.
 * 프론트는 이 DTO의 JSON 필드로 농가명·연락처·주소·납품 소요일·활성 상태를 주고받는다.
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FarmsDTO {
    private Long farmId;
    private Long businessId;
    private String farmName;
    private String contactNumber;
    private String address;
    private Integer deliveryLeadDays;
    private String isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
