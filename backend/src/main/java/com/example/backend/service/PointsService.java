package com.example.backend.service;

import com.example.backend.entity.Order;
import com.example.backend.entity.PointsRecord;
import com.example.backend.entity.User;

import java.util.List;

public interface PointsService {
    PointsRecord addPoints(User user, int points, String reason, String relatedType, Long relatedId);
    PointsRecord addPointsFromOrder(Order order);
    List<PointsRecord> getUserPointsRecords(Long userId);
}
