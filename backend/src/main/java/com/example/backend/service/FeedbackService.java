package com.example.backend.service;

import com.example.backend.entity.Feedback;

import java.util.List;

public interface FeedbackService {
    Feedback createFeedback(Feedback feedback, Long userId);
    Feedback updateFeedback(Long id, Feedback feedback);
    Feedback replyFeedback(Long id, String reply);
    void deleteFeedback(Long id);
    Feedback getFeedbackById(Long id);
    List<Feedback> getUserFeedbacks(Long userId);
    List<Feedback> getAllFeedbacks();
    List<Feedback> getFeedbacksByStatus(Integer status);
    Long getUnrepliedCountByUserId(Long userId);
}
