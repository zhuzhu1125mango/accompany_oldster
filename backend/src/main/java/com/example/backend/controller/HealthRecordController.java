package com.example.backend.controller;

import com.example.backend.dto.HealthRecordDTO;
import com.example.backend.dto.HealthCheckRecordDTO;
import com.example.backend.dto.UserBriefDTO;
import com.example.backend.entity.HealthRecord;
import com.example.backend.entity.HealthCheckRecord;
import com.example.backend.entity.User;
import com.example.backend.repository.HealthRecordRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.HealthRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/health-records")
@PreAuthorize("hasAnyAuthority('elderly_user', 'companion', 'community_admin', 'system_admin')")
public class HealthRecordController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger(HealthRecordController.class);

    private final HealthRecordService healthRecordService;
    private final UserRepository userRepository;
    private final HealthRecordRepository healthRecordRepository;

    @Autowired
    public HealthRecordController(HealthRecordService healthRecordService, UserRepository userRepository,
                                  HealthRecordRepository healthRecordRepository) {
        this.healthRecordService = healthRecordService;
        this.userRepository = userRepository;
        this.healthRecordRepository = healthRecordRepository;
    }

    @PostMapping
    public ResponseEntity<HealthRecordDTO> createHealthRecord(@RequestBody HealthRecordDTO healthRecordDTO, Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        healthRecordDTO.setUserId(currentUser.getId());
        logger.info("创建健康档案: 用户ID {}", currentUser.getId());
        
        HealthRecord healthRecord = healthRecordService.createHealthRecord(healthRecordDTO);
        HealthRecordDTO responseDTO = convertToDTO(healthRecord);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<HealthRecordDTO> updateHealthRecord(@PathVariable Long id, @RequestBody HealthRecordDTO healthRecordDTO, Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        logger.info("更新健康档案: {}, 当前用户ID: {}", id, currentUser.getId());
        
        HealthRecord existingRecord = healthRecordService.getHealthRecordById(id);
        if (!isAdmin(currentUser) && !currentUser.getId().equals(existingRecord.getUser().getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        healthRecordDTO.setUserId(existingRecord.getUser().getId());
        HealthRecord healthRecord = healthRecordService.updateHealthRecord(id, healthRecordDTO);
        HealthRecordDTO responseDTO = convertToDTO(healthRecord);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/me")
    public ResponseEntity<HealthRecordDTO> getMyHealthRecord(Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        logger.info("获取当前用户健康档案: 用户ID {}", currentUser.getId());
        
        HealthRecord healthRecord = healthRecordService.getHealthRecordByUserId(currentUser.getId());
        if (healthRecord == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        HealthRecordDTO responseDTO = convertToDTO(healthRecord);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyAuthority('community_admin', 'system_admin')")
    public ResponseEntity<HealthRecordDTO> getHealthRecordByUserId(@PathVariable Long userId, Authentication auth) {
        logger.info("管理员获取健康档案: 用户ID {}", userId);
        
        HealthRecord healthRecord = healthRecordService.getHealthRecordByUserId(userId);
        if (healthRecord == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        HealthRecordDTO responseDTO = convertToDTO(healthRecord);
        return ResponseEntity.ok(responseDTO);
    }

    @PostMapping("/health-check-records")
    public ResponseEntity<HealthCheckRecordDTO> addHealthCheckRecord(@RequestBody HealthCheckRecordDTO healthCheckRecordDTO, Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        logger.info("添加健康检查记录: 健康档案ID {}, 当前用户ID: {}", healthCheckRecordDTO.getHealthRecordId(), currentUser.getId());
        
        HealthRecord healthRecord = healthRecordRepository.findById(healthCheckRecordDTO.getHealthRecordId())
                .orElseThrow(() -> new RuntimeException("健康档案不存在"));
        
        if (!isAdmin(currentUser) && !currentUser.getId().equals(healthRecord.getUser().getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        HealthCheckRecord healthCheckRecord = healthRecordService.addHealthCheckRecord(healthCheckRecordDTO);
        HealthCheckRecordDTO responseDTO = new HealthCheckRecordDTO();
        BeanUtils.copyProperties(healthCheckRecord, responseDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @PutMapping("/health-check-records/{id}")
    public ResponseEntity<HealthCheckRecordDTO> updateHealthCheckRecord(@PathVariable Long id, @RequestBody HealthCheckRecordDTO healthCheckRecordDTO, Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        logger.info("更新健康检查记录: {}, 当前用户ID: {}", id, currentUser.getId());
        
        HealthCheckRecord existingRecord = healthRecordService.getHealthCheckRecordById(id);
        HealthRecord healthRecord = healthRecordRepository.findById(existingRecord.getHealthRecord().getId())
                .orElseThrow(() -> new RuntimeException("健康档案不存在"));
        
        if (!isAdmin(currentUser) && !currentUser.getId().equals(healthRecord.getUser().getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        HealthCheckRecord healthCheckRecord = healthRecordService.updateHealthCheckRecord(id, healthCheckRecordDTO);
        HealthCheckRecordDTO responseDTO = new HealthCheckRecordDTO();
        BeanUtils.copyProperties(healthCheckRecord, responseDTO);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/health-check-records/{id}")
    public ResponseEntity<Void> deleteHealthCheckRecord(@PathVariable Long id, Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        logger.info("删除健康检查记录: {}, 当前用户ID: {}", id, currentUser.getId());
        
        HealthCheckRecord existingRecord = healthRecordService.getHealthCheckRecordById(id);
        HealthRecord healthRecord = healthRecordRepository.findById(existingRecord.getHealthRecord().getId())
                .orElseThrow(() -> new RuntimeException("健康档案不存在"));
        
        if (!isAdmin(currentUser) && !currentUser.getId().equals(healthRecord.getUser().getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        healthRecordService.deleteHealthCheckRecord(id);
        return ResponseEntity.noContent().build();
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