package com.example.backend.dto;

import lombok.Data;

import java.util.List;

@Data
public class HealthRecordDTO {
    private Long id;
    private Long userId;
    private String bloodType;
    private String allergies;
    private String chronicDiseases;
    private String medications;
    private String emergencyContact;
    private String emergencyPhone;
    private String notes;
    private UserBriefDTO user;
    private List<HealthCheckRecordDTO> healthCheckRecords;
}