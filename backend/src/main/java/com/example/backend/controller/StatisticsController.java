package com.example.backend.controller;

import com.example.backend.service.StatisticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@PreAuthorize("hasAnyAuthority('community_admin', 'system_admin')")
public class StatisticsController {

    private static final Logger logger = LoggerFactory.getLogger(StatisticsController.class);

    private final StatisticsService statisticsService;

    @Autowired
    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverview() {
        logger.info("获取统计数据概览");
        Map<String, Object> statistics = statisticsService.getOverview();
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/orders/by-status")
    public ResponseEntity<List<Map<String, Object>>> getOrdersByStatus() {
        logger.info("获取订单状态分布");
        List<Map<String, Object>> statusData = statisticsService.getOrdersByStatus();
        return ResponseEntity.ok(statusData);
    }

    @GetMapping("/orders/trend")
    public ResponseEntity<List<Map<String, Object>>> getOrderTrend(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        logger.info("获取订单趋势");
        List<Map<String, Object>> trendData = statisticsService.getOrderTrend(startDate, endDate);
        return ResponseEntity.ok(trendData);
    }

    @GetMapping("/users/by-role")
    public ResponseEntity<List<Map<String, Object>>> getUsersByRole() {
        logger.info("获取用户角色分布");
        List<Map<String, Object>> roleData = statisticsService.getUsersByRole();
        return ResponseEntity.ok(roleData);
    }

    @GetMapping("/services/types")
    public ResponseEntity<List<Map<String, Object>>> getServicesByType() {
        logger.info("获取服务类型分布");
        List<Map<String, Object>> serviceTypeData = statisticsService.getServicesByType();
        return ResponseEntity.ok(serviceTypeData);
    }

    @GetMapping("/evaluations/ratings")
    public ResponseEntity<List<Map<String, Object>>> getRatingsDistribution() {
        logger.info("获取评分分布");
        List<Map<String, Object>> ratingData = statisticsService.getRatingsDistribution();
        return ResponseEntity.ok(ratingData);
    }
}