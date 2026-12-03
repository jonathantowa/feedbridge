package com.feedbridge.api.farm.repository;
/*
 * 농가별 사료 보유량을 농가·상품 기준으로 조회하고 중복 여부를 확인하는 Repository이다.
 */

import com.feedbridge.api.farm.entity.FarmFeedProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FarmFeedProfileRepository extends JpaRepository<FarmFeedProfile, Long> {
    long countByFarmFarmId(Long farmId);
    List<FarmFeedProfile> findAllByFarmFarmId(Long farmId);
    boolean existsByFarmFarmIdAndProductId(Long farmId, Long productId);
}
