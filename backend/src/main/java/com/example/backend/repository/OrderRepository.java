package com.example.backend.repository;

import com.example.backend.entity.Order;
import com.example.backend.entity.OrderStatus;
import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Order findByOrderNo(String orderNo);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.user LEFT JOIN FETCH o.companion LEFT JOIN FETCH o.service s LEFT JOIN FETCH s.serviceType LEFT JOIN FETCH o.orderStatus WHERE o.user = :user")
    List<Order> findByUserWithDetails(@Param("user") User user);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.user LEFT JOIN FETCH o.companion LEFT JOIN FETCH o.service s LEFT JOIN FETCH s.serviceType LEFT JOIN FETCH o.orderStatus WHERE o.companion = :companion")
    List<Order> findByCompanionWithDetails(@Param("companion") User companion);

    List<Order> findByOrderStatus(OrderStatus orderStatus);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.user LEFT JOIN FETCH o.companion LEFT JOIN FETCH o.service s LEFT JOIN FETCH s.serviceType LEFT JOIN FETCH o.orderStatus LEFT JOIN FETCH o.hospital WHERE o.user = :user AND o.orderStatus = :orderStatus")
    List<Order> findByUserAndOrderStatus(@Param("user") User user, @Param("orderStatus") OrderStatus orderStatus);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.user LEFT JOIN FETCH o.companion LEFT JOIN FETCH o.service s LEFT JOIN FETCH s.serviceType LEFT JOIN FETCH o.orderStatus LEFT JOIN FETCH o.hospital WHERE o.companion = :companion AND o.orderStatus = :orderStatus")
    List<Order> findByCompanionAndOrderStatus(@Param("companion") User companion, @Param("orderStatus") OrderStatus orderStatus);

    @Query("SELECT COUNT(o) FROM Order o")
    Long countTotalOrders();

    @Query("SELECT SUM(o.amount) FROM Order o WHERE o.orderStatus.id = 4")
    Double sumCompletedOrderAmount();

    @Query("SELECT o.orderStatus.name, COUNT(o) FROM Order o GROUP BY o.orderStatus.id")
    List<Object[]> countOrdersByStatus();

    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderStatus.id = :statusId")
    Long countByOrderStatusId(@Param("statusId") Long statusId);

    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    List<Order> findOrdersBetweenDates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT DATE(o.createdAt), COUNT(o) FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate GROUP BY DATE(o.createdAt)")
    List<Object[]> countOrdersByDate(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.user LEFT JOIN FETCH o.companion LEFT JOIN FETCH o.service s LEFT JOIN FETCH s.serviceType LEFT JOIN FETCH o.orderStatus LEFT JOIN FETCH o.hospital")
    List<Order> findAllWithDetails();

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.user LEFT JOIN FETCH o.companion LEFT JOIN FETCH o.service s LEFT JOIN FETCH s.serviceType LEFT JOIN FETCH o.orderStatus LEFT JOIN FETCH o.hospital WHERE o.id = :id")
    Optional<Order> findByIdWithDetails(@Param("id") Long id);

    @Lock(LockModeType.OPTIMISTIC)
    @Query("SELECT o FROM Order o WHERE o.id = :id")
    Optional<Order> findByIdWithOptimisticLock(@Param("id") Long id);

    @Query("SELECT o FROM Order o WHERE o.companion = :companion AND o.orderStatus.name NOT IN :excludeStatuses")
    List<Order> findByCompanionAndOrderStatus_NameNotIn(
            @Param("companion") User companion,
            @Param("excludeStatuses") List<String> excludeStatuses);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.orderStatus WHERE o.orderNo = :orderNo")
    Optional<Order> findByOrderNoWithDetails(@Param("orderNo") String orderNo);

    @Query("SELECT o.companion.id, COUNT(o) FROM Order o WHERE o.companion.id IN :companionIds AND o.orderStatus.name NOT IN :excludeStatuses GROUP BY o.companion.id")
    List<Object[]> findIncompleteOrderCountByCompanionIds(
            @Param("companionIds") List<Long> companionIds,
            @Param("excludeStatuses") List<String> excludeStatuses);
}