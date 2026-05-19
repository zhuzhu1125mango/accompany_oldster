package com.example.backend.controller;

import com.example.backend.entity.Feedback;
import com.example.backend.entity.User;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.FeedbackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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
    public ResponseEntity<Feedback> createFeedback(@RequestBody Feedback feedback) {
        logger.info("创建反馈请求");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        Long userId = getUserIdFromUsername(username);
        Feedback createdFeedback = feedbackService.createFeedback(feedback, userId);
        return ResponseEntity.ok(createdFeedback);
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Feedback> updateFeedback(@PathVariable Long id, @RequestBody Feedback feedback) {
        logger.info("更新反馈请求，ID: {}", id);
        Feedback updatedFeedback = feedbackService.updateFeedback(id, feedback);
        return ResponseEntity.ok(updatedFeedback);
    }

    @PutMapping("/{id}/reply")
    @PreAuthorize("hasAnyAuthority('community_admin', 'system_admin')")
    public ResponseEntity<Feedback> replyFeedback(@PathVariable Long id, @RequestBody Map<String, String> request) {
        logger.info("回复反馈请求，ID: {}", id);
        String reply = request.get("reply");
        Feedback feedback = feedbackService.replyFeedback(id, reply);
        return ResponseEntity.ok(feedback);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('community_admin', 'system_admin')")
    public ResponseEntity<Map<String, String>> deleteFeedback(@PathVariable Long id) {
        logger.info("删除反馈请求，ID: {}", id);
        feedbackService.deleteFeedback(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "删除成功");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Feedback> getFeedbackById(@PathVariable Long id) {
        logger.info("获取反馈详情请求，ID: {}", id);
        Feedback feedback = feedbackService.getFeedbackById(id);
        return ResponseEntity.ok(feedback);
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Feedback>> getMyFeedbacks() {
        logger.info("获取我的反馈列表请求");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        Long userId = getUserIdFromUsername(username);
        List<Feedback> feedbacks = feedbackService.getUserFeedbacks(userId);
        return ResponseEntity.ok(feedbacks);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('community_admin', 'system_admin')")
    public ResponseEntity<List<Feedback>> getAllFeedbacks() {
        logger.info("获取所有反馈列表请求");
        List<Feedback> feedbacks = feedbackService.getAllFeedbacks();
        return ResponseEntity.ok(feedbacks);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyAuthority('community_admin', 'system_admin')")
    public ResponseEntity<List<Feedback>> getFeedbacksByStatus(@PathVariable Integer status) {
        logger.info("根据状态获取反馈列表请求，状态: {}", status);
        List<Feedback> feedbacks = feedbackService.getFeedbacksByStatus(status);
        return ResponseEntity.ok(feedbacks);
    }

    @GetMapping("/unread-count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Long>> getUnrepliedCount() {
        logger.info("获取未回复反馈数量请求");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        Long userId = getUserIdFromUsername(username);
        Long count = feedbackService.getUnrepliedCountByUserId(userId);
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }

    private Long getUserIdFromUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return user.getId();
    }
}
