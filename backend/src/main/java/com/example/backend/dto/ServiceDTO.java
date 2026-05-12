package com.example.backend.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ServiceDTO {
    private Long id;
    private Long serviceTypeId;
    private Long companionId;
    private String name;
    private String description;
    private Double price;
    private Integer duration;
    private Integer status;
    private LocalDateTime createdAt;
    private ServiceTypeDTO serviceType;
    private UserBriefDTO companion;
}