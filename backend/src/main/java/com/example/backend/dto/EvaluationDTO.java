package com.example.backend.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EvaluationDTO {
    private Long id;
    private Long orderId;
    private Long userId;
    private Long serviceId;
    private Integer rating;
    private String comment;
    private String tags;
    private LocalDateTime createdAt;
    private UserBriefDTO user;
    private String serviceName;
}