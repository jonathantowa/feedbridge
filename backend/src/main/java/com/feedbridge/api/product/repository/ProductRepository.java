package com.feedbridge.api.product.repository;

import com.feedbridge.api.product.entity.Product;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** products 테이블의 조회와 사업자 연결 여부를 담당한다. */
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByOrderByBusinessIdAscProductCodeAsc();

    boolean existsByBusinessId(Long businessId);
}
