package com.example.backend.controller;

import com.example.backend.entity.Feedback;
import com.example.backend.entity.User;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.FeedbackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedbacks")
public class FeedbackController {

    private static final Logger logger = LoggerFactory.getLogger(FeedbackController.class);

    private final FeedbackService feedbackService;
    private final UserRepository userRepository;

    @Autowired
    public FeedbackController(FeedbackService feedbackService, UserRepository userRepository) {
        this.feedbackService = feedbackService;
        this.userRepository = userRepository;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> createFeedback(@RequestBody Feedback feedback) {
        logger.info("创建反馈请求");
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            Long userId = getUserIdFromUsername(username);
            Feedback createdFeedback = feedbackService.createFeedback(feedback, userId);
            return ResponseEntity.ok(createdFeedback);
        } catch (Exception e) {
            logger.error("创建反馈失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> updateFeedback(@PathVariable Long id, @RequestBody Feedback feedback) {
        logger.info("更新反馈请求，ID: {}", id);
        try {
            Feedback updatedFeedback = feedbackService.updateFeedback(id, feedback);
            return ResponseEntity.ok(updatedFeedback);
        } catch (Exception e) {
            logger.error("更新反馈失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PutMapping("/{id}/reply")
    @PreAuthorize("hasAnyRole('community_admin', 'system_admin')")
    public ResponseEntity<?> replyFeedback(@PathVariable Long id, @RequestBody Map<String, String> request) {
        logger.info("回复反馈请求，ID: {}", id);
        try {
            String reply = request.get("reply");
            Feedback feedback = feedbackService.replyFeedback(id, reply);
            return ResponseEntity.ok(feedback);
        } catch (Exception e) {
            logger.error("回复反馈失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('community_admin', 'system_admin')")
    public ResponseEntity<?> deleteFeedback(@PathVariable Long id) {
        logger.info("删除反馈请求，ID: {}", id);
        try {
            feedbackService.deleteFeedback(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("删除反馈失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getFeedbackById(@PathVariable Long id) {
        logger.info("获取反馈详情请求，ID: {}", id);
        try {
            Feedback feedback = feedbackService.getFeedbackById(id);
            return ResponseEntity.ok(feedback);
        } catch (Exception e) {
            logger.error("获取反馈详情失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getMyFeedbacks() {
        logger.info("获取我的反馈列表请求");
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            Long userId = getUserIdFromUsername(username);
            List<Feedback> feedbacks = feedbackService.getUserFeedbacks(userId);
            return ResponseEntity.ok(feedbacks);
        } catch (Exception e) {
            logger.error("获取我的反馈列表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('community_admin', 'system_admin')")
    public ResponseEntity<?> getAllFeedbacks() {
        logger.info("获取所有反馈列表请求");
        try {
            List<Feedback> feedbacks = feedbackService.getAllFeedbacks();
            return ResponseEntity.ok(feedbacks);
        } catch (Exception e) {
            logger.error("获取所有反馈列表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('community_admin', 'system_admin')")
    public ResponseEntity<?> getFeedbacksByStatus(@PathVariable Integer status) {
        logger.info("根据状态获取反馈列表请求，状态: {}", status);
        try {
            List<Feedback> feedbacks = feedbackService.getFeedbacksByStatus(status);
            return ResponseEntity.ok(feedbacks);
        } catch (Exception e) {
            logger.error("根据状态获取反馈列表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    private Long getUserIdFromUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return user.getId();
    }
}
