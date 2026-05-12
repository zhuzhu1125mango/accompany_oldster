package com.example.backend.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatisticsService {
    Map<String, Object> getOverview();
    List<Map<String, Object>> getOrdersByStatus();
    List<Map<String, Object>> getOrderTrend(LocalDate startDate, LocalDate endDate);
    List<Map<String, Object>> getUsersByRole();
    List<Map<String, Object>> getServicesByType();
    List<Map<String, Object>> getRatingsDistribution();
}