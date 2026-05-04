package com.example.backend.repository;

import com.example.backend.entity.HealthRecord;
import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HealthRecordRepository extends JpaRepository<HealthRecord, Long> {
    // 根据用户查找健康档案
    HealthRecord findByUser(User user);
}