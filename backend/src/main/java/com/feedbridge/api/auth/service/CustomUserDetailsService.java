package com.feedbridge.api.auth.service;
import com.feedbridge.api.auth.entity.Account;
import com.feedbridge.api.auth.repository.AccountRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/*
 * Spring Security가 로그인 인증에 사용할 사용자 정보를 구성하는 서비스이다.
 * SecurityConfig의 formLogin 설정에 따라 /api/login 요청이 들어오면 Spring Security가 loadUserByUsername()을 호출한다.
 * 주석 적용 위치(이 코드 블록의 주석 포함 기준):
 * - loadUserByUsername(): 44행부터
 * - isAccountUsable(): 82행부터
 * 분석 흐름: SecurityConfig 로그인 필터 → loadUserByUsername() → AccountRepository → UserDetails → PasswordEncoder.matches()
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {
    // 로그인 아이디를 기준으로 Account를 조회하는 Repository
    private final AccountRepository accountRepository;
    public CustomUserDetailsService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }
    /*
     * 로그인 아이디로 계정을 조회하고 Spring Security용 UserDetails를 만든다.
     * 입력:
     * - loginId: 로그인 화면에서 전달된 사용자 아이디
     * 처리:
     * 1. AccountRepository에서 loginId와 일치하는 계정을 조회한다.
     * 2. 계정이 없으면 UsernameNotFoundException을 발생시킨다.
     * 3. 계정에 연결된 사업자가 없거나 활성 상태인지 확인한다.
     * 4. 로그인 아이디, 비밀번호 해시, 권한, 사용 가능 여부를 UserDetails에 담는다.
     * 반환:
     * - Spring Security가 비밀번호 검증과 권한 확인에 사용할 UserDetails 객체
     * 검증 이유:
     * - 비활성 계정은 로그인할 수 없어야 한다.
     * - 비활성 사업자에 소속된 BUSINESS 계정도 로그인할 수 없어야 한다.
     * - password()에는 평문 비밀번호가 아닌 DB의 passwordHash를 전달한다.
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String loginId) throws UsernameNotFoundException {
        // 로그인 아이디가 일치하는 계정 조회
        Account account = accountRepository.findByLoginId(loginId)
                .orElseThrow(() -> new UsernameNotFoundException("계정을 찾을 수 없습니다."));
        /*
         * MASTER 계정처럼 사업자 연결이 없으면 true이다.
         * 사업자에 연결된 계정은 해당 사업자도 활성 상태여야 한다.
         */
        boolean businessActive = account.getBusiness() == null
                || "Y".equals(account.getBusiness().getIsActive());
        /*
         * User.withUsername()은 Spring Security 기본 UserDetails 객체를 만든다.
         * roles("BUSINESS")를 전달하면 Spring Security 내부에서는 ROLE_BUSINESS 권한으로 관리한다.
         */
        return User.withUsername(account.getLoginId())
                .password(account.getPasswordHash())
                .roles(account.getRole())
                // 계정 또는 연결 사업자가 비활성 상태이면 로그인 불가
                .disabled(!"Y".equals(account.getIsActive()) || !businessActive)
                .build();
    }
    /*
     * 이미 로그인한 계정이 현재도 API를 사용할 수 있는지 확인한다.
     * 입력:
     * - loginId: 현재 세션에 저장된 로그인 사용자 아이디
     * 처리:
     * 1. 로그인 아이디로 계정을 다시 조회한다.
     * 2. 계정 활성 상태가 Y인지 확인한다.
     * 3. 사업자에 연결된 경우 사업자 활성 상태도 Y인지 확인한다.
     * 반환:
     * - 계정과 연결 사업자가 모두 사용 가능하면 true
     * - 계정이 없거나 비활성 상태이면 false
     * 검증 이유:
     * - 로그인 후 계정 또는 사업자가 비활성화될 수 있다.
     * - SecurityConfig의 보조 필터가 이 결과를 사용해 기존 세션을 차단한다.
     */
    @Transactional(readOnly = true)
    public boolean isAccountUsable(String loginId) {
        return accountRepository.findByLoginId(loginId)
                .map(account -> "Y".equals(account.getIsActive())
                        && (account.getBusiness() == null
                        || "Y".equals(account.getBusiness().getIsActive())))
                .orElse(false);
    }
}
