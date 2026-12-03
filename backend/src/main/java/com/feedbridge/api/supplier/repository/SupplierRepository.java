package com.feedbridge.api.supplier.repository;
/*
 * 사업자별 공급업체 조회와 연결 데이터 존재 여부 확인을 담당하는 Repository이다.
 */

import com.feedbridge.api.supplier.entity.Supplier;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    Optional<Supplier> findBySupplierId(Long supplierId);
    List<Supplier> findAllByBusinessBusinessId(Long businessId);
    boolean existsByBusinessBusinessId(Long businessId);
}
