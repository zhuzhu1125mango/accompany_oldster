package com.example.backend.service.impl;

import com.example.backend.entity.Order;
import com.example.backend.entity.PointsRecord;
import com.example.backend.entity.User;
import com.example.backend.repository.PointsRecordRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.PointsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PointsServiceImpl implements PointsService {

    private static final Logger logger = LoggerFactory.getLogger(PointsServiceImpl.class);

    private final PointsRecordRepository pointsRecordRepository;
    private final UserRepository userRepository;

    @Autowired
    public PointsServiceImpl(PointsRecordRepository pointsRecordRepository, UserRepository userRepository) {
        this.pointsRecordRepository = pointsRecordRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public PointsRecord addPoints(User user, int points, String reason, String relatedType, Long relatedId) {
        logger.info("Adding {} points to user {}: {}", points, user.getId(), reason);
        
        // 更新用户积分
        Integer currentPoints = user.getPoints();
        if (currentPoints == null) {
            currentPoints = 0;
        }
        int newBalance = currentPoints + points;
        user.setPoints(newBalance);
        userRepository.save(user);

        // 创建积分记录
        PointsRecord record = new PointsRecord();
        record.setUser(user);
        record.setPointsChange(points);
        record.setBalanceAfter(newBalance);
        record.setReason(reason);
        record.setRelatedType(relatedType);
        record.setRelatedId(relatedId);

        return pointsRecordRepository.save(record);
    }

    @Override
    @Transactional
    public PointsRecord addPointsFromOrder(Order order) {
        User companion = order.getCompanion();
        if (companion == null) {
            logger.warn("Order {} has no companion, skipping points", order.getId());
            return null;
        }

        // 按照订单金额的10倍计算积分（与现有逻辑保持一致）
        int points = (int) (order.getAmount() * 10);
        String reason = String.format("完成订单 %s，金额 %.2f 元", order.getOrderNo(), order.getAmount());
        
        return addPoints(companion, points, reason, "ORDER", order.getId());
    }

    @Override
    public List<PointsRecord> getUserPointsRecords(Long userId) {
        logger.info("Getting points records for user {}", userId);
        return pointsRecordRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
