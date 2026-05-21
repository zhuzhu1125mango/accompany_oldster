package com.example.backend.service.impl;

import com.example.backend.dto.HealthRecordDTO;
import com.example.backend.dto.HealthCheckRecordDTO;
import com.example.backend.entity.HealthRecord;
import com.example.backend.entity.HealthCheckRecord;
import com.example.backend.entity.User;
import com.example.backend.repository.HealthRecordRepository;
import com.example.backend.repository.HealthCheckRecordRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.HealthRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class HealthRecordServiceImpl implements HealthRecordService {

    private static final Logger logger = LoggerFactory.getLogger(HealthRecordServiceImpl.class);

    private final HealthRecordRepository healthRecordRepository;
    private final HealthCheckRecordRepository healthCheckRecordRepository;
    private final UserRepository userRepository;

    @Autowired
    public HealthRecordServiceImpl(HealthRecordRepository healthRecordRepository, HealthCheckRecordRepository healthCheckRecordRepository, UserRepository userRepository) {
        this.healthRecordRepository = healthRecordRepository;
        this.healthCheckRecordRepository = healthCheckRecordRepository;
        this.userRepository = userRepository;
    }

    @Override
    public HealthRecord createHealthRecord(HealthRecordDTO healthRecordDTO) {
        logger.info("创建健康档案: 用户ID {}", healthRecordDTO.getUserId());
        try {
            // 检查用户是否已存在健康档案
            if (healthRecordDTO.getUserId() != null) {
                User user = userRepository.findById(healthRecordDTO.getUserId())
                        .orElseThrow(() -> new RuntimeException("用户不存在"));
                if (healthRecordRepository.findByUser(user).isPresent()) {
                    throw new RuntimeException("该用户已存在健康档案");
                }
            }
            
            HealthRecord healthRecord = new HealthRecord();
            BeanUtils.copyProperties(healthRecordDTO, healthRecord);

            // 关联用户
            if (healthRecordDTO.getUserId() != null) {
                User user = userRepository.findById(healthRecordDTO.getUserId())
                        .orElseThrow(() -> new RuntimeException("用户不存在"));
                healthRecord.setUser(user);
            }

            return healthRecordRepository.save(healthRecord);
        } catch (Exception e) {
            logger.error("创建健康档案失败: {}", e.getMessage());
            throw new RuntimeException("创建健康档案失败: " + e.getMessage());
        }
    }

    @Override
    public HealthRecord updateHealthRecord(Long id, HealthRecordDTO healthRecordDTO) {
        logger.info("更新健康档案: {}", id);
        try {
            HealthRecord healthRecord = healthRecordRepository.findById(id).orElseThrow(() -> new RuntimeException("健康档案不存在"));
            BeanUtils.copyProperties(healthRecordDTO, healthRecord);

            // 关联用户
            if (healthRecordDTO.getUserId() != null) {
                User user = userRepository.findById(healthRecordDTO.getUserId())
                        .orElseThrow(() -> new RuntimeException("用户不存在"));
                healthRecord.setUser(user);
            }

            return healthRecordRepository.save(healthRecord);
        } catch (Exception e) {
            logger.error("更新健康档案失败: {}", e.getMessage());
            throw new RuntimeException("更新健康档案失败: " + e.getMessage());
        }
    }

    @Override
    public HealthRecord getHealthRecordByUserId(Long userId) {
        logger.info("根据用户ID获取健康档案: {}", userId);
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        return healthRecordRepository.findByUser(user).orElse(null);
    }

    @Override
    public HealthRecord getHealthRecordById(Long id) {
        logger.info("根据ID获取健康档案: {}", id);
        return healthRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("健康档案不存在"));
    }

    @Override
    public HealthCheckRecord addHealthCheckRecord(HealthCheckRecordDTO healthCheckRecordDTO) {
        logger.info("添加健康检查记录: 健康档案ID {}", healthCheckRecordDTO.getHealthRecordId());
        try {
            HealthCheckRecord healthCheckRecord = new HealthCheckRecord();
            BeanUtils.copyProperties(healthCheckRecordDTO, healthCheckRecord);

            // 关联健康档案
            if (healthCheckRecordDTO.getHealthRecordId() != null) {
                HealthRecord healthRecord = healthRecordRepository.findById(healthCheckRecordDTO.getHealthRecordId())
                        .orElseThrow(() -> new RuntimeException("健康档案不存在"));
                healthCheckRecord.setHealthRecord(healthRecord);
            }

            return healthCheckRecordRepository.save(healthCheckRecord);
        } catch (Exception e) {
            logger.error("添加健康检查记录失败: {}", e.getMessage());
            throw new RuntimeException("添加健康检查记录失败: " + e.getMessage());
        }
    }

    @Override
    public HealthCheckRecord updateHealthCheckRecord(Long id, HealthCheckRecordDTO healthCheckRecordDTO) {
        logger.info("更新健康检查记录: {}", id);
        try {
            HealthCheckRecord healthCheckRecord = healthCheckRecordRepository.findById(id).orElseThrow(() -> new RuntimeException("健康检查记录不存在"));
            BeanUtils.copyProperties(healthCheckRecordDTO, healthCheckRecord);

            // 关联健康档案
            if (healthCheckRecordDTO.getHealthRecordId() != null) {
                HealthRecord healthRecord = healthRecordRepository.findById(healthCheckRecordDTO.getHealthRecordId())
                        .orElseThrow(() -> new RuntimeException("健康档案不存在"));
                healthCheckRecord.setHealthRecord(healthRecord);
            }

            return healthCheckRecordRepository.save(healthCheckRecord);
        } catch (Exception e) {
            logger.error("更新健康检查记录失败: {}", e.getMessage());
            throw new RuntimeException("更新健康检查记录失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteHealthCheckRecord(Long id) {
        logger.info("删除健康检查记录: {}", id);
        try {
            healthCheckRecordRepository.deleteById(id);
        } catch (Exception e) {
            logger.error("删除健康检查记录失败: {}", e.getMessage());
            throw new RuntimeException("删除健康检查记录失败: " + e.getMessage());
        }
    }

    @Override
    public HealthCheckRecord getHealthCheckRecordById(Long id) {
        logger.info("根据ID获取健康检查记录: {}", id);
        return healthCheckRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("健康检查记录不存在"));
    }
}