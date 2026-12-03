package com.feedbridge.api.auth.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/*
 * accounts 테이블과 연결되는 계정 Entity이다.
 *
 * Entity는 DB 컬럼과 필드를 연결하고,
 * Service가 setter를 사용해 계정 값을 입력·수정한다.
 * 주석 적용 위치(현재 코드의 주석 포함 기준):
 * - accountId: 34행부터
 * - business: 45행부터
 * - passwordHash: 61행부터
 * - role·isActive·생성·수정 시각: 71행부터
 * 분석 흐름: AccountService → Account Setter → AccountRepository → accounts 테이블
 */

@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
public class Account {

    /*
     * @Column의 nullable·length는 schema.sql의 Oracle 컬럼 명세를 표현한다.
     * DB는 NOT NULL·UNIQUE·CHECK·FK 제약을 수행하고, Service는 중복 아이디·권한·사업자 연결을 검증한다.
     * Bean Validation은 현재 요청 DTO에 적용하지 않으며, 이후 @Valid 도입 시 DTO에서 별도로 처리한다.
     */

    // accounts 테이블의 기본키
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_id")
    private Long accountId;

    /*
     * 계정이 소속된 사업자이다.
     *
     * 여러 Account가 하나의 Business에 소속될 수 있으므로 ManyToOne 관계이다.
     * MASTER 계정은 사업자에 속하지 않을 수 있으므로 null이 가능하다.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id")
    private Business business;

    // 로그인 화면에서 입력하는 계정 아이디
    @Column(name = "login_id", nullable = false, length = 100)
    private String loginId;

    /*
     * 평문 비밀번호가 아닌 Salt 포함 해시 문자열을 저장한다.
     *
     * AccountService가 PasswordEncoder.encode()를 호출한 뒤 setter로 저장한다.
     */
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    /*
     * 계정 권한이다.
     *
     * 예: MASTER, BUSINESS
     * Spring Security에서는 ROLE_MASTER, ROLE_BUSINESS 권한으로 사용된다.
     */
    @Column(name = "role", nullable = false, length = 20)
    private String role;

    /*
     * 계정 사용 상태이다.
     *
     * Y: 활성
     * N: 비활성
     */
    @Column(name = "is_active", nullable = false, length = 1)
    private String isActive;

    // 계정 생성 시각
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 계정 정보의 마지막 수정 시각
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
