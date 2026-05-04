package com.example.backend.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HealthCheckRecordDTO {
    private Long id;
    private Long healthRecordId;
    private LocalDateTime checkDate;
    private String checkType;
    private String result;
    private String doctorAdvice;
    private String attachmentUrl;
}