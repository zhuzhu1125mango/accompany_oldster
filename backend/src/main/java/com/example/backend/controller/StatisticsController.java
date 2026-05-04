package com.example.backend.controller;

import com.example.backend.entity.ServiceType;
import com.example.backend.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/statistics")
@PreAuthorize("hasAnyRole('community_admin', 'system_admin')")
public class StatisticsController {

    private static final Logger logger = LoggerFactory.getLogger(StatisticsController.class);

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final EvaluationRepository evaluationRepository;
    private final ServiceRepository serviceRepository;
    private final ServiceTypeRepository serviceTypeRepository;

    @Autowired
    public StatisticsController(OrderRepository orderRepository, UserRepository userRepository,
                               EvaluationRepository evaluationRepository, ServiceRepository serviceRepository,
                               ServiceTypeRepository serviceTypeRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.evaluationRepository = evaluationRepository;
        this.serviceRepository = serviceRepository;
        this.serviceTypeRepository = serviceTypeRepository;
    }

    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverview() {
        logger.info("获取统计数据概览");

        Map<String, Object> statistics = new HashMap<>();

        Long totalOrders = orderRepository.countTotalOrders();
        Double totalRevenue = orderRepository.sumCompletedOrderAmount();
        Long totalUsers = userRepository.countTotalUsers();
        Double avgRating = evaluationRepository.getAverageRating();

        statistics.put("totalOrders", totalOrders != null ? totalOrders : 0);
        statistics.put("totalRevenue", totalRevenue != null ? totalRevenue : 0.0);
        statistics.put("totalUsers", totalUsers != null ? totalUsers : 0);
        statistics.put("avgRating", avgRating != null ? avgRating : 0.0);

        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/orders/by-status")
    public ResponseEntity<List<Map<String, Object>>> getOrdersByStatus() {
        logger.info("获取订单状态分布");

        List<Object[]> results = orderRepository.countOrdersByStatus();
        List<Map<String, Object>> statusData = new ArrayList<>();

        Map<String, String> colorMap = Map.of(
            "已完成", "#28a745",
            "待服务", "#ffc107",
            "服务中", "#17a2b8",
            "待确认", "#6c757d",
            "已取消", "#dc3545"
        );

        Long totalOrders = orderRepository.countTotalOrders();

        for (Object[] result : results) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", result[0]);
            item.put("count", result[1]);
            int count = ((Number) result[1]).intValue();
            item.put("percentage", totalOrders > 0 ? (count * 100.0 / totalOrders) : 0);
            item.put("color", colorMap.getOrDefault(result[0], "#667eea"));
            statusData.add(item);
        }

        return ResponseEntity.ok(statusData);
    }

    @GetMapping("/orders/trend")
    public ResponseEntity<List<Map<String, Object>>> getOrderTrend(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        logger.info("获取订单趋势");

        if (startDate == null) {
            startDate = LocalDate.now().minusDays(7);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        List<Object[]> results = orderRepository.countOrdersByDate(startDateTime, endDateTime);
        List<Map<String, Object>> trendData = new ArrayList<>();

        for (Object[] result : results) {
            Map<String, Object> item = new HashMap<>();
            item.put("date", result[0].toString());
            item.put("count", ((Number) result[1]).intValue());
            trendData.add(item);
        }

        return ResponseEntity.ok(trendData);
    }

    @GetMapping("/users/by-role")
    public ResponseEntity<List<Map<String, Object>>> getUsersByRole() {
        logger.info("获取用户角色分布");

        List<Object[]> results = userRepository.countUsersByRole();
        List<Map<String, Object>> roleData = new ArrayList<>();

        Map<String, String> colorMap = Map.of(
            "老人用户", "#667eea",
            "陪诊员", "#f093fb",
            "社区管理员", "#4ade80",
            "系统管理员", "#ff9800"
        );

        Long totalUsers = userRepository.countTotalUsers();

        for (Object[] result : results) {
            Map<String, Object> item = new HashMap<>();
            String roleName = result[0].toString();
            item.put("name", roleName);
            item.put("count", result[1]);
            int count = ((Number) result[1]).intValue();
            item.put("percentage", totalUsers > 0 ? (count * 100.0 / totalUsers) : 0);
            item.put("color", colorMap.getOrDefault(roleName, "#667eea"));
            roleData.add(item);
        }

        return ResponseEntity.ok(roleData);
    }

    @GetMapping("/services/types")
    public ResponseEntity<List<Map<String, Object>>> getServicesByType() {
        logger.info("获取服务类型分布");

        List<Map<String, Object>> serviceTypeData = new ArrayList<>();

        var services = serviceRepository.findAll();
        Map<Long, Long> countByType = services.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getServiceType().getId(),
                        Collectors.counting()
                ));

        var serviceTypes = serviceTypeRepository.findAll();
        Map<Long, String> typeNameMap = serviceTypes.stream()
                .collect(Collectors.toMap(ServiceType::getId, ServiceType::getName));

        for (var entry : countByType.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("typeId", entry.getKey());
            item.put("name", typeNameMap.getOrDefault(entry.getKey(), "未知类型"));
            item.put("count", entry.getValue());
            serviceTypeData.add(item);
        }

        return ResponseEntity.ok(serviceTypeData);
    }

    @GetMapping("/evaluations/ratings")
    public ResponseEntity<List<Map<String, Object>>> getRatingsDistribution() {
        logger.info("获取评分分布");

        List<Object[]> results = evaluationRepository.countByRating();
        List<Map<String, Object>> ratingData = new ArrayList<>();

        for (Object[] result : results) {
            Map<String, Object> item = new HashMap<>();
            item.put("rating", result[0]);
            item.put("count", result[1]);
            ratingData.add(item);
        }

        return ResponseEntity.ok(ratingData);
    }
}