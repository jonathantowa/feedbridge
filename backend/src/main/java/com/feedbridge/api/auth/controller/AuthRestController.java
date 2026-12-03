package com.feedbridge.api.auth.controller;
import com.feedbridge.api.auth.dto.BusinessesDTO;
import com.feedbridge.api.auth.dto.LoginUserResponseDTO;
import com.feedbridge.api.auth.entity.Account;
import com.feedbridge.api.auth.repository.AccountRepository;
import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
/*
 * 로그인 완료 후 현재 인증 사용자의 정보를 반환하는 REST Controller이다.
 * 주석 적용 위치(이 코드 블록의 주석 포함 기준):
 * - me(): 31행부터
 * 분석 흐름: React session 확인 → GET /api/auth/me → Principal → AccountRepository → LoginUserResponseDTO
 */
@RestController
@RequestMapping("/api/auth")
public class AuthRestController {
    // 현재 로그인 사용자의 Account 정보를 조회한다.
    private final AccountRepository accountRepository;
    public AuthRestController(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }
    /*
     * 현재 로그인 사용자의 계정·사업자 정보를 반환한다.
     * 입력:
     * - principal: Spring Security가 인증 완료 후 제공하는 현재 사용자 정보
     * 처리:
     * 1. principal.getName()으로 현재 로그인 아이디를 가져온다.
     * 2. 로그인 아이디로 Account를 조회한다.
     * 3. 계정에 사업자가 연결되어 있으면 BusinessesDTO로 변환한다.
     * 4. 계정 정보와 사업자 정보를 LoginUserResponseDTO로 묶는다.
     * 반환:
     * - 현재 로그인 사용자의 계정·사업자 정보가 담긴 ResponseEntity
     * 참고:
     * - MASTER 계정처럼 사업자에 연결되지 않은 계정은 businessId와 business가 null이다.
     */
    @GetMapping("/me")
    public ResponseEntity<LoginUserResponseDTO> me(Principal principal) {
        Account account = accountRepository.findByLoginId(principal.getName())
                .orElseThrow(() -> new IllegalStateException("인증 계정을 찾을 수 없습니다."));
        // Account 엔티티를 그대로 반환하지 않고 사업자 응답용 DTO로 변환한다.
        BusinessesDTO business = account.getBusiness() == null ? null : new BusinessesDTO(
                account.getBusiness().getBusinessId(),
                account.getBusiness().getBusinessNumber(),
                account.getBusiness().getBusinessName(),
                account.getBusiness().getContactNumber(),
                account.getBusiness().getAddress(),
                account.getBusiness().getIsActive(),
                account.getBusiness().getCreatedAt(),
                account.getBusiness().getUpdatedAt()
        );
        return ResponseEntity.ok(new LoginUserResponseDTO(
                account.getAccountId(),
                account.getBusiness() == null ? null : account.getBusiness().getBusinessId(),
                account.getLoginId(),
                account.getRole(),
                account.getIsActive(),
                business
        ));
    }
}
