package com.feedbridge.api.auth.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
/*
 * /api/auth/me 요청의 응답 데이터를 담는 DTO이다.
 * 로그인 비밀번호 해시는 응답에 포함하지 않는다.
 * 프론트엔드는 이 DTO로 로그인 상태, 사용자 아이디, 권한, 사업자 정보를 확인한다.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginUserResponseDTO {
    // 현재 로그인한 계정 번호
    private Long accountId;
    // 계정이 소속된 사업자 번호, MASTER 계정은 null 가능
    private Long businessId;
    // 현재 로그인한 사용자 아이디
    private String loginId;
    // 계정 권한 예: MASTER, BUSINESS
    private String role;
    // 계정 활성 상태: Y 또는 N
    private String isActive;
    // 소속 사업자 상세 정보, 사업자 미연결 계정은 null 가능
    private BusinessesDTO business;
}
