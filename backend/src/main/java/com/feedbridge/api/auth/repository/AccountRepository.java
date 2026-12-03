package com.feedbridge.api.auth.repository;

import com.feedbridge.api.auth.entity.Account;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/*
 * Account Entity의 DB 조회·저장을 담당하는 Repository이다.
 *
 * JpaRepository<Account, Long>을 상속하므로
 * save(), findAll(), findById(), delete(), flush() 같은 기본 JPA 메서드를 사용할 수 있다.
 *
 * 아래 메서드는 메서드 이름을 기반으로 Spring Data JPA가 쿼리를 만드는
 * 파생 쿼리 메서드이다.
 * 주석 적용 위치(현재 코드의 주석 포함 기준):
 * - findByLoginId(): 31행부터
 * - 중복 검사 메서드: 48행부터
 * - 사업자 연결·MASTER 계정 수 확인 메서드: 69행부터
 */
public interface AccountRepository extends JpaRepository<Account, Long> {

    /*
     * 로그인 아이디로 계정을 조회한다.
     *
     * 사용 위치:
     * - CustomUserDetailsService의 로그인 인증
     * - SecurityConfig 보조 필터의 계정 활성 상태 확인
     *
     * 반환:
     * - 계정이 있으면 Optional<Account>
     * - 없으면 빈 Optional
     */
    Optional<Account> findByLoginId(String loginId);

    /*
     * accountId로 계정 한 건을 조회한다.
     *
     * 사용 위치:
     * - AccountService의 개별조회·수정·비활성화·삭제
     */
    Optional<Account> findByAccountId(Long accountId);

    /*
     * 같은 로그인 아이디를 가진 계정이 존재하는지 확인한다.
     *
     * 사용 위치:
     * - AccountService.create()의 아이디 중복 검사
     *
     * 반환:
     * - 중복 계정이 있으면 true
     * - 없으면 false
     */
    boolean existsByLoginId(String loginId);

    /*
     * 수정 대상 계정을 제외하고 같은 로그인 아이디가 존재하는지 확인한다.
     *
     * 예:
     * - 3번 계정이 자신의 기존 아이디를 그대로 저장하면 false
     * - 다른 계정이 사용하는 아이디로 변경하면 true
     */
    boolean existsByLoginIdAndAccountIdNot(
            String loginId,
            Long accountId
    );

    /*
     * 특정 사업자에 연결된 계정이 하나라도 있는지 확인한다.
     *
     * 사용 위치:
     * - 사업자 실제 삭제 전 연결 계정 존재 여부 확인
     */
    boolean existsByBusinessBusinessId(Long businessId);

    /*
     * 특정 권한과 활성 상태를 가진 계정 수를 계산한다.
     *
     * 사용 위치:
     * - 마지막 활성 MASTER 계정 삭제 방지
     */
    long countByRoleAndIsActive(String role, String isActive);
}
