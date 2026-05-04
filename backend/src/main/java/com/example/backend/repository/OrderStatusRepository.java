package com.example.backend.repository;

import com.example.backend.entity.OrderStatus;
import com.example.backend.entity.OrderStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OrderStatusRepository extends JpaRepository<OrderStatus, Long> {
    Optional<OrderStatus> findByName(String name);

    default OrderStatus findByEnum(OrderStatusEnum statusEnum) {
        return findByName(statusEnum.getDisplayName())
            .orElseThrow(() -> new RuntimeException("订单状态不存在: " + statusEnum.getDisplayName()));
    }
}