package com.feedbridge.api.farm.repository;
/*
 * 농가별 일일 소비 기록을 조회하고 농가·상품·사용일 중복 여부를 확인하는 Repository이다.
 */

import com.feedbridge.api.farm.entity.FarmDailyConsumption;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface FarmDailyConsumptionRepository extends JpaRepository<FarmDailyConsumption, Long> {
    long countByFarmFarmId(Long farmId);
    List<FarmDailyConsumption> findAllByFarmFarmIdOrderByUsageDateDesc(Long farmId);
    boolean existsByFarmFarmIdAndProductIdAndUsageDate(Long farmId, Long productId, LocalDate usageDate);
}
