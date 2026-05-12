package com.example.backend.service.impl;

import com.example.backend.repository.*;
import com.example.backend.service.StatisticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    private static final Logger logger = LoggerFactory.getLogger(StatisticsServiceImpl.class);

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final EvaluationRepository evaluationRepository;
    private final ServiceRepository serviceRepository;
    private final ServiceTypeRepository serviceTypeRepository;

    @Autowired
    public StatisticsServiceImpl(OrderRepository orderRepository, UserRepository userRepository,
                               EvaluationRepository evaluationRepository, ServiceRepository serviceRepository,
                               ServiceTypeRepository serviceTypeRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.evaluationRepository = evaluationRepository;
        this.serviceRepository = serviceRepository;
        this.serviceTypeRepository = serviceTypeRepository;
    }

    @Override
    public Map<String, Object> getOverview() {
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

        return statistics;
    }

    @Override
    public List<Map<String, Object>> getOrdersByStatus() {
        logger.info("获取订单状态分布");

        List<Object[]> results = orderRepository.countOrdersByStatus();
        List<Map<String, Object>> statusData = new ArrayList<>();

        Map<String, String> colorMap = getOrderStatusColorMap();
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

        return statusData;
    }

    @Override
    public List<Map<String, Object>> getOrderTrend(LocalDate startDate, LocalDate endDate) {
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

        return trendData;
    }

    @Override
    public List<Map<String, Object>> getUsersByRole() {
        logger.info("获取用户角色分布");

        List<Object[]> results = userRepository.countUsersByRole();
        List<Map<String, Object>> roleData = new ArrayList<>();

        Map<String, String> colorMap = getUserRoleColorMap();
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

        return roleData;
    }

    @Override
    public List<Map<String, Object>> getServicesByType() {
        logger.info("获取服务类型分布");

        /**
         * 【性能修复】改用数据库端 SQL 聚合查询替代 findAll() + 内存分组。
         * 原逻辑：serviceRepository.findAll() 加载所有服务到内存后分组。
         * 新逻辑：直接在数据库端聚合，只返回 typeId + name + count 三列。
         */
        List<Object[]> results = serviceRepository.countServicesByType();
        List<Map<String, Object>> serviceTypeData = new ArrayList<>();

        for (Object[] result : results) {
            Map<String, Object> item = new HashMap<>();
            item.put("typeId", result[0]);
            item.put("name", result[1]);
            item.put("count", ((Number) result[2]).longValue());
            serviceTypeData.add(item);
        }

        return serviceTypeData;
    }

    @Override
    public List<Map<String, Object>> getRatingsDistribution() {
        logger.info("获取评分分布");

        List<Object[]> results = evaluationRepository.countByRating();
        List<Map<String, Object>> ratingData = new ArrayList<>();

        for (Object[] result : results) {
            Map<String, Object> item = new HashMap<>();
            item.put("rating", result[0]);
            item.put("count", result[1]);
            ratingData.add(item);
        }

        return ratingData;
    }

    private Map<String, String> getOrderStatusColorMap() {
        Map<String, String> colorMap = new HashMap<>();
        colorMap.put("已完成", "#28a745");
        colorMap.put("待服务", "#ffc107");
        colorMap.put("服务中", "#17a2b8");
        colorMap.put("待确认", "#6c757d");
        colorMap.put("已取消", "#dc3545");
        return colorMap;
    }

    private Map<String, String> getUserRoleColorMap() {
        Map<String, String> colorMap = new HashMap<>();
        colorMap.put("老人用户", "#667eea");
        colorMap.put("陪诊员", "#f093fb");
        colorMap.put("社区管理员", "#4ade80");
        colorMap.put("系统管理员", "#ff9800");
        return colorMap;
    }
}