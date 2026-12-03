package com.feedbridge.api.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/*
 * businesses 테이블과 연결되는 사업자 Entity이다.
 *
 * Entity는 DB 컬럼과 필드를 연결한다.
 * 사업자 생성·수정·비활성화에 필요한 값은 BusinessService에서 setter로 입력한다.
 * 주석 적용 위치(현재 코드의 주석 포함 기준):
 * - businessId: 36행부터
 * - businessNumber·businessName·연락처·주소: 41행부터
 * - isActive: 59행부터
 * - 생성·수정 시각: 70행부터
 * 분석 흐름: BusinessService → Business Setter → BusinessRepository → businesses 테이블
 *
 * @Column의 nullable·length는 schema.sql의 Oracle 컬럼 명세를 표현한다.
 * DB는 NOT NULL·UNIQUE·CHECK 제약을 수행하고, Service는 사업자번호 중복과 삭제 가능 여부를 검증한다.
 * Bean Validation은 현재 요청 DTO에 적용하지 않으며, 이후 @Valid 도입 시 DTO에서 별도로 처리한다.
 */
@Entity
@Table(name = "businesses")
@Getter
@Setter
@NoArgsConstructor
public class Business {

    // businesses 테이블의 기본키
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "business_id")
    private Long businessId;

    // 사업자를 구분하는 사업자등록번호
    @Column(name = "business_number", nullable = false, length = 20)
    private String businessNumber;

    // 화면에 표시하는 사업자명
    @Column(name = "business_name", nullable = false, length = 100)
    private String businessName;

    // 사업자 연락처
    @Column(name = "contact_number", length = 30)
    private String contactNumber;

    // 사업자 주소
    @Column(name = "address", length = 255)
    private String address;

    /*
     * 사업자 운영 상태이다.
     *
     * Y: 활성
     * N: 비활성
     *
     * 비활성 사업자에 속한 BUSINESS 계정은 로그인할 수 없다.
     */
    @Column(name = "is_active", nullable = false, length = 1)
    private String isActive;

    // 사업자 생성 시각
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 사업자 정보 마지막 수정 시각
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
