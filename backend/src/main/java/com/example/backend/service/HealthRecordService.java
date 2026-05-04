package com.example.backend.service;

import com.example.backend.dto.HealthRecordDTO;
import com.example.backend.dto.HealthCheckRecordDTO;
import com.example.backend.entity.HealthRecord;
import com.example.backend.entity.HealthCheckRecord;

public interface HealthRecordService {
    // 创建健康档案
    HealthRecord createHealthRecord(HealthRecordDTO healthRecordDTO);
    // 更新健康档案
    HealthRecord updateHealthRecord(Long id, HealthRecordDTO healthRecordDTO);
    // 根据用户ID获取健康档案
    HealthRecord getHealthRecordByUserId(Long userId);
    // 添加健康检查记录
    HealthCheckRecord addHealthCheckRecord(HealthCheckRecordDTO healthCheckRecordDTO);
    // 更新健康检查记录
    HealthCheckRecord updateHealthCheckRecord(Long id, HealthCheckRecordDTO healthCheckRecordDTO);
    // 删除健康检查记录
    void deleteHealthCheckRecord(Long id);
}