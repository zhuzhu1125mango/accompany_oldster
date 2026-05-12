package com.example.backend.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderDTO {
    private Long id;
    private String orderNo;
    private Long userId;
    private Long serviceId;
    private Long companionId;
    private Long hospitalId;
    private Long orderStatusId;
    private Integer status;
    private Double amount;
    private Double totalAmount;
    private String patientName;
    private String patientPhone;
    private String patientIdCard;
    private LocalDateTime appointmentTime;
    private LocalDateTime actualServiceTime;
    private LocalDateTime paymentTime;
    private LocalDateTime completionTime;
    private LocalDateTime cancelTime;
    private String cancelReason;
    private String notes;
    private UserBriefDTO user;
    private ServiceDTO service;
    private UserBriefDTO companion;
    private HospitalDTO hospital;
    private String orderStatusName;
    private EvaluationDTO evaluation;
}