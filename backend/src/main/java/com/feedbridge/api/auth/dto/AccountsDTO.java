package com.feedbridge.api.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
/*
 * 계정 CRUD 요청·응답 데이터를 전달하는 DTO이다.
 * 주석 적용 위치(현재 코드의 주석 포함 기준):
 * - 계정·사업자 식별 필드: 15행부터
 * - passwordHash: 계정 생성·수정 요청에서 평문 비밀번호를 담는 현재 구현의 필드
 * - 역할·활성 상태·생성·수정 시각: 19행부터
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountsDTO {
    // 계정과 소속 사업자를 식별하는 값
    private Long accountId;
    private Long businessId;
    private String loginId;
    private String passwordHash;
    private String role;
    private String isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
