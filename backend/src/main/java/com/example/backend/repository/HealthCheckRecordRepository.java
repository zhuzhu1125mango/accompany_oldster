package com.example.backend.repository;

import com.example.backend.entity.HealthCheckRecord;
import com.example.backend.entity.HealthRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HealthCheckRecordRepository extends JpaRepository<HealthCheckRecord, Long> {
    // 根据健康档案查找健康检查记录
    List<HealthCheckRecord> findByHealthRecord(HealthRecord healthRecord);
}