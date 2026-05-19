package com.example.backend.service;

import com.example.backend.dto.HealthRecordDTO;
import com.example.backend.dto.HealthCheckRecordDTO;
import com.example.backend.entity.HealthRecord;
import com.example.backend.entity.HealthCheckRecord;

public interface HealthRecordService {
    HealthRecord createHealthRecord(HealthRecordDTO healthRecordDTO);
    HealthRecord updateHealthRecord(Long id, HealthRecordDTO healthRecordDTO);
    HealthRecord getHealthRecordByUserId(Long userId);
    HealthRecord getHealthRecordById(Long id);
    HealthCheckRecord addHealthCheckRecord(HealthCheckRecordDTO healthCheckRecordDTO);
    HealthCheckRecord updateHealthCheckRecord(Long id, HealthCheckRecordDTO healthCheckRecordDTO);
    void deleteHealthCheckRecord(Long id);
    HealthCheckRecord getHealthCheckRecordById(Long id);
}