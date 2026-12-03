package com.feedbridge.api.order.repository;

import com.feedbridge.api.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
    long countByFarmFarmId(Long farmId);
}
