package com.example.backend.repository;

import com.example.backend.entity.Order;
import com.example.backend.entity.OrderStatus;
import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Order findByOrderNo(String orderNo);
    List<Order> findByUser(User user);
    List<Order> findByCompanion(User companion);
    List<Order> findByOrderStatus(OrderStatus orderStatus);
    List<Order> findByUserAndOrderStatus(User user, OrderStatus orderStatus);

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
}