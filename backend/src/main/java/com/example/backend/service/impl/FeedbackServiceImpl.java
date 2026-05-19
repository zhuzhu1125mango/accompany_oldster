package com.example.backend.service.impl;

import com.example.backend.entity.Feedback;
import com.example.backend.entity.User;
import com.example.backend.repository.FeedbackRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.FeedbackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FeedbackServiceImpl implements FeedbackService {

    private static final Logger logger = LoggerFactory.getLogger(FeedbackServiceImpl.class);

    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;

    @Autowired
    public FeedbackServiceImpl(FeedbackRepository feedbackRepository, UserRepository userRepository) {
        this.feedbackRepository = feedbackRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Feedback createFeedback(Feedback feedback, Long userId) {
        logger.info("创建反馈，用户ID: {}", userId);
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            feedback.setUser(user);
            return feedbackRepository.save(feedback);
        } catch (Exception e) {
            logger.error("创建反馈失败: {}", e.getMessage());
            throw new RuntimeException("创建反馈失败: " + e.getMessage());
        }
    }

    @Override
    public Feedback updateFeedback(Long id, Feedback feedback) {
        logger.info("更新反馈，ID: {}", id);
        try {
            Feedback existingFeedback = feedbackRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("反馈不存在"));
            if (feedback.getType() != null) {
                existingFeedback.setType(feedback.getType());
            }
            if (feedback.getContent() != null) {
                existingFeedback.setContent(feedback.getContent());
            }
            if (feedback.getStatus() != null) {
                existingFeedback.setStatus(feedback.getStatus());
            }
            return feedbackRepository.save(existingFeedback);
        } catch (Exception e) {
            logger.error("更新反馈失败: {}", e.getMessage());
            throw new RuntimeException("更新反馈失败: " + e.getMessage());
        }
    }

    @Override
    public Feedback replyFeedback(Long id, String reply) {
        logger.info("回复反馈，ID: {}", id);
        try {
            Feedback feedback = feedbackRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("反馈不存在"));
            feedback.setReply(reply);
            feedback.setStatus(2); // 已处理
            return feedbackRepository.save(feedback);
        } catch (Exception e) {
            logger.error("回复反馈失败: {}", e.getMessage());
            throw new RuntimeException("回复反馈失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteFeedback(Long id) {
        logger.info("删除反馈，ID: {}", id);
        try {
            feedbackRepository.deleteById(id);
        } catch (Exception e) {
            logger.error("删除反馈失败: {}", e.getMessage());
            throw new RuntimeException("删除反馈失败: " + e.getMessage());
        }
    }

    @Override
    public Feedback getFeedbackById(Long id) {
        logger.info("根据ID获取反馈，ID: {}", id);
        return feedbackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("反馈不存在"));
    }

    @Override
    public List<Feedback> getUserFeedbacks(Long userId) {
        logger.info("获取用户反馈列表，用户ID: {}", userId);
        List<Feedback> feedbacks = feedbackRepository.findByUserIdWithUser(userId);
        logger.info("用户ID {} 查询到 {} 条反馈", userId, feedbacks.size());
        return feedbacks;
    }

    @Override
    public List<Feedback> getAllFeedbacks() {
        logger.info("获取所有反馈");
        return feedbackRepository.findAllWithUser();
    }

    @Override
    public List<Feedback> getFeedbacksByStatus(Integer status) {
        logger.info("根据状态获取反馈列表，状态: {}", status);
        return feedbackRepository.findByStatusWithUser(status);
    }

    @Override
    public Long getUnrepliedCountByUserId(Long userId) {
        logger.info("获取用户未回复反馈数量，用户ID: {}", userId);
        try {
            Long count = feedbackRepository.countUnrepliedByUserId(userId);
            logger.info("用户ID {} 未回复反馈数量: {}", userId, count != null ? count : 0);
            return count != null ? count : 0L;
        } catch (Exception e) {
            logger.error("获取未回复反馈数量失败，用户ID: {}, 错误: {}", userId, e.getMessage());
            return 0L;
        }
    }
}
