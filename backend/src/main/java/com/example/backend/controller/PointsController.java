package com.example.backend.controller;

import com.example.backend.entity.PointsRecord;
import com.example.backend.entity.User;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.PointsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/points")
public class PointsController {

    private static final Logger logger = LoggerFactory.getLogger(PointsController.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final PointsService pointsService;
    private final UserRepository userRepository;

    @Autowired
    public PointsController(PointsService pointsService, UserRepository userRepository) {
        this.pointsService = pointsService;
        this.userRepository = userRepository;
    }

    @GetMapping("/records")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Map<String, Object>>> getMyPointsRecords() {
        logger.info("Getting points records for current user");
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            List<PointsRecord> records = pointsService.getUserPointsRecords(user.getId());
            List<Map<String, Object>> result = records.stream()
                    .map(this::convertToMap)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Failed to get points records", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/records/{userId}")
    @PreAuthorize("hasAnyAuthority('system_admin', 'community_admin')")
    public ResponseEntity<List<Map<String, Object>>> getUserPointsRecords(@PathVariable Long userId) {
        logger.info("Getting points records for user {}", userId);
        try {
            List<PointsRecord> records = pointsService.getUserPointsRecords(userId);
            List<Map<String, Object>> result = records.stream()
                    .map(this::convertToMap)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Failed to get points records for user {}", userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    private Map<String, Object> convertToMap(PointsRecord record) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", record.getId());
        map.put("pointsChange", record.getPointsChange());
        map.put("balanceAfter", record.getBalanceAfter());
        map.put("reason", record.getReason());
        map.put("relatedType", record.getRelatedType());
        map.put("relatedId", record.getRelatedId());
        map.put("createdAt", record.getCreatedAt() != null ? record.getCreatedAt().format(DATE_FORMATTER) : null);
        return map;
    }
}
