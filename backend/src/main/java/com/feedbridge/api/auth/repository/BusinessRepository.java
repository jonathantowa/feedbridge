package com.feedbridge.api.auth.repository;

import com.feedbridge.api.auth.entity.Business;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/*
 * Business Entity의 DB 조회·저장을 담당하는 Repository이다.
 *
 * JpaRepository<Business, Long>을 상속하므로
 * save(), findAll(), findById(), delete(), flush() 등의 기본 JPA 메서드를 사용할 수 있다.
 * 주석 적용 위치(현재 코드의 주석 포함 기준):
 * - findByBusinessId(): 18행부터
 * - 사업자번호 중복 검사 메서드: 21행부터
 */
public interface BusinessRepository extends JpaRepository<Business, Long> {

    // businessId로 사업자 한 건을 조회
    Optional<Business> findByBusinessId(Long businessId);

    // 사업자 등록 전 사업자번호 중복 확인
    boolean existsByBusinessNumber(String businessNumber);

    // 수정 대상 사업자를 제외한 사업자번호 중복 확인
    boolean existsByBusinessNumberAndBusinessIdNot(
            String businessNumber,
            Long businessId
    );
}
