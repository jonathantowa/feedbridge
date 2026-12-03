package com.feedbridge.api.supplier.repository;
/*
 * 공급업체별 상품 연결의 조회·중복 검사·상품 활성 상태 검증을 담당하는 Repository이다.
 */

import com.feedbridge.api.supplier.entity.SupplierProduct;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SupplierProductRepository extends JpaRepository<SupplierProduct, Long> {
    Optional<SupplierProduct> findBySupplierProductId(Long supplierProductId);
    List<SupplierProduct> findAllBySupplierBusinessBusinessId(Long businessId);
    List<SupplierProduct> findAllBySupplierSupplierId(Long supplierId);
    boolean existsBySupplierSupplierId(Long supplierId);
    boolean existsBySupplierSupplierIdAndProductId(Long supplierId, Long productId);

    @Query(value = "select count(*) > 0 from products p where p.product_id = :productId " +
            "and p.business_id = :businessId and p.is_active = 'Y'", nativeQuery = true)
    boolean existsActiveProductByBusinessId(@Param("productId") Long productId,
                                            @Param("businessId") Long businessId);
}
