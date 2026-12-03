package com.feedbridge.api.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
/*
 * 사업자 정보를 API 요청·응답으로 전달하는 DTO이다.
 * 주석 적용 위치(현재 코드의 주석 포함 기준):
 * - 사업자 식별·기본 정보 필드: 15행부터
 * - 활성 상태·생성·수정 시각 필드: 20행부터
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BusinessesDTO {
    // 사업자 식별자와 사업자 기본 정보
    private Long businessId;
    private String businessNumber;
    private String businessName;
    private String contactNumber;
    private String address;
    private String isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
