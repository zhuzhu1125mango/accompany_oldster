package com.example.backend.controller;

import com.example.backend.dto.HealthRecordDTO;
import com.example.backend.dto.HealthCheckRecordDTO;
import com.example.backend.dto.UserBriefDTO;
import com.example.backend.entity.HealthRecord;
import com.example.backend.entity.HealthCheckRecord;
import com.example.backend.service.HealthRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/health-records")
@PreAuthorize("hasAnyRole('elderly_user', 'companion', 'community_admin', 'system_admin')")
public class HealthRecordController {

    private static final Logger logger = LoggerFactory.getLogger(HealthRecordController.class);

    private final HealthRecordService healthRecordService;

    @Autowired
    public HealthRecordController(HealthRecordService healthRecordService) {
        this.healthRecordService = healthRecordService;
    }

    @PostMapping
    public ResponseEntity<HealthRecordDTO> createHealthRecord(@RequestBody HealthRecordDTO healthRecordDTO) {
        logger.info("创建健康档案: 用户ID {}", healthRecordDTO.getUserId());
        try {
            HealthRecord healthRecord = healthRecordService.createHealthRecord(healthRecordDTO);
            HealthRecordDTO responseDTO = convertToDTO(healthRecord);
            return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
        } catch (Exception e) {
            logger.error("创建健康档案失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<HealthRecordDTO> updateHealthRecord(@PathVariable Long id, @RequestBody HealthRecordDTO healthRecordDTO) {
        logger.info("更新健康档案: {}", id);
        try {
            HealthRecord healthRecord = healthRecordService.updateHealthRecord(id, healthRecordDTO);
            HealthRecordDTO responseDTO = convertToDTO(healthRecord);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("更新健康档案失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<HealthRecordDTO> getHealthRecordByUserId(@PathVariable Long userId) {
        logger.info("根据用户ID获取健康档案: {}", userId);
        try {
            HealthRecord healthRecord = healthRecordService.getHealthRecordByUserId(userId);
            if (healthRecord == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            HealthRecordDTO responseDTO = convertToDTO(healthRecord);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("获取健康档案失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/health-check-records")
    public ResponseEntity<HealthCheckRecordDTO> addHealthCheckRecord(@RequestBody HealthCheckRecordDTO healthCheckRecordDTO) {
        logger.info("添加健康检查记录: 健康档案ID {}", healthCheckRecordDTO.getHealthRecordId());
        try {
            HealthCheckRecord healthCheckRecord = healthRecordService.addHealthCheckRecord(healthCheckRecordDTO);
            HealthCheckRecordDTO responseDTO = new HealthCheckRecordDTO();
            BeanUtils.copyProperties(healthCheckRecord, responseDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
        } catch (Exception e) {
            logger.error("添加健康检查记录失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/health-check-records/{id}")
    public ResponseEntity<HealthCheckRecordDTO> updateHealthCheckRecord(@PathVariable Long id, @RequestBody HealthCheckRecordDTO healthCheckRecordDTO) {
        logger.info("更新健康检查记录: {}", id);
        try {
            HealthCheckRecord healthCheckRecord = healthRecordService.updateHealthCheckRecord(id, healthCheckRecordDTO);
            HealthCheckRecordDTO responseDTO = new HealthCheckRecordDTO();
            BeanUtils.copyProperties(healthCheckRecord, responseDTO);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("更新健康检查记录失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/health-check-records/{id}")
    public ResponseEntity<Void> deleteHealthCheckRecord(@PathVariable Long id) {
        logger.info("删除健康检查记录: {}", id);
        try {
            healthRecordService.deleteHealthCheckRecord(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("删除健康检查记录失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private HealthRecordDTO convertToDTO(HealthRecord healthRecord) {
        HealthRecordDTO dto = new HealthRecordDTO();
        BeanUtils.copyProperties(healthRecord, dto);

        if (healthRecord.getUser() != null) {
            dto.setUserId(healthRecord.getUser().getId());
            UserBriefDTO userBrief = new UserBriefDTO();
            userBrief.setId(healthRecord.getUser().getId());
            userBrief.setUsername(healthRecord.getUser().getUsername());
            userBrief.setName(healthRecord.getUser().getName());
            userBrief.setAge(healthRecord.getUser().getAge());
            userBrief.setGender(healthRecord.getUser().getGender());
            dto.setUser(userBrief);
        }

        if (healthRecord.getHealthCheckRecords() != null) {
            List<HealthCheckRecordDTO> healthCheckRecordDTOs = healthRecord.getHealthCheckRecords().stream()
                    .map(record -> {
                        HealthCheckRecordDTO recordDTO = new HealthCheckRecordDTO();
                        BeanUtils.copyProperties(record, recordDTO);
                        return recordDTO;
                    })
                    .collect(Collectors.toList());
            dto.setHealthCheckRecords(healthCheckRecordDTOs);
        }

        return dto;
    }
}