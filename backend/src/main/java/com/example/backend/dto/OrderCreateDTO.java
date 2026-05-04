package com.example.backend.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderCreateDTO {
    private Long serviceId;
    private Integer quantity;
    private Double totalAmount;
    private LocalDateTime serviceDate;
    private String remark;
    private Long companionId;
}