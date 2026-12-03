package com.feedbridge.api.farm.repository;
/*
 * Farm Entity의 조회·저장을 담당하는 Spring Data JPA Repository이다.
 * 메서드명 기반 파생 쿼리로 사업자별 농가 조회와 연결 데이터 존재 여부를 확인한다.
 */

import com.feedbridge.api.farm.entity.Farm;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
public interface FarmRepository extends JpaRepository<Farm, Long> {
    Optional<Farm> findByFarmId(Long farmId);

    List<Farm> findAllByBusinessBusinessId(Long businessId);

    boolean existsByBusinessBusinessId(Long businessId);

}
